package tiicorp.controller;

import io.javalin.http.Handler;

import org.javamoney.moneta.Money;
import org.javamoney.moneta.function.MonetaryFunctions;
import tiicorp.model.DateHelper;
import tiicorp.model.Expense;
import tiicorp.model.MoneyHelper;
import tiicorp.model.PaymentRequest;
import tiicorp.model.Person;
import tiicorp.persistence.ExpenseDAO;
import tiicorp.persistence.PersonDAO;
import tiicorp.server.Routes;
import tiicorp.server.ServiceRegistry;
import tiicorp.server.TiiCorpServer;

import javax.money.Monetary;
import javax.money.MonetaryAmount;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ExpensesController {

    public static final Handler view = context -> {
        ExpenseDAO expensesDAO = ServiceRegistry.lookup(ExpenseDAO.class);
        Person personLoggedIn = TiiCorpServer.getPersonLoggedIn(context);

        Collection<Expense> expenses = expensesDAO.findExpensesForPerson(personLoggedIn)
                .stream()
                .filter(expense -> !expense.isFullyPaidByOthers())
                .collect(Collectors.toList());
        MonetaryAmount totalExpenses = expenses.stream()
                .map(Expense::amountLessPaymentsReceived)
                .reduce(MonetaryFunctions.sum())
                .orElse(Money.zero(Monetary.getCurrency("ZAR")));

        Map<String, Object> viewModel = Map.of("expenses", expenses, "totalExpenses", totalExpenses);
        context.render("expenses.html", viewModel);
    };

    public static final Handler paymentRequestsReceived = context -> {
        ExpenseDAO expensesDAO = ServiceRegistry.lookup(ExpenseDAO.class);
        Person personLoggedIn = TiiCorpServer.getPersonLoggedIn(context);

        Collection<PaymentRequest> paymentRequestsReceived = expensesDAO.findPaymentRequestsReceived(personLoggedIn);
        MonetaryAmount totalPaymentRequestsReceived = paymentRequestsReceived.stream()
                .filter(paymentRequest -> !paymentRequest.isPaid())
                .map(PaymentRequest::getAmountToPay)
                .reduce(MonetaryFunctions.sum())
                .orElse(Money.zero(Monetary.getCurrency("ZAR")));
        Map<String, Object> viewModel = Map.of("paymentRequestsReceived", paymentRequestsReceived, "totalPaymentRequestsReceived", totalPaymentRequestsReceived);

        context.render("paymentrequests_received.html", viewModel);

    };

    public static final Handler viewNewExpenseForm = context -> {
        context.render("newexpense.html");
    };

    public static final Handler paymentRequestsSent = context -> {
        ExpenseDAO expensesDAO = ServiceRegistry.lookup(ExpenseDAO.class);
        Person personLoggedIn = TiiCorpServer.getPersonLoggedIn(context);

        Collection<PaymentRequest> paymentRequestsSent = expensesDAO.findPaymentRequestsSent(personLoggedIn);
        MonetaryAmount totalPaymentRequestsSent = paymentRequestsSent.stream()
                .filter(paymentRequest -> !paymentRequest.isPaid())
                .map(PaymentRequest::getAmountToPay)
                .reduce(MonetaryFunctions.sum())
                .orElse(Money.zero(Monetary.getCurrency("ZAR")));

        Map<String, Object> viewModel = Map.of("paymentRequestsSent", paymentRequestsSent, "totalPaymentRequestsSent", totalPaymentRequestsSent);

        context.render("paymentrequests_sent.html", viewModel);
    };

    public static final Handler addExpense = context -> {
        ExpenseDAO expensesDAO = ServiceRegistry.lookup(ExpenseDAO.class);
        Person personLoggedIn = TiiCorpServer.getPersonLoggedIn(context);

        String description = context.formParam("description");
        String dateParam = context.formParam("date");
        String amountParam = context.formParam("amount");

        LocalDate date = LocalDate.parse(dateParam, DateHelper.DD_MM_YYYY);
        MonetaryAmount amount = MoneyHelper.amountOf(Integer.parseInt(amountParam));

        Expense newExpense = new Expense(personLoggedIn, description, amount, date);
        expensesDAO.save(newExpense);

        context.redirect(Routes.EXPENSES);
    };

    public static final Handler paymentRequest = context -> {
        ExpenseDAO expensesDAO = ServiceRegistry.lookup(ExpenseDAO.class);

        String expenseId = context.queryParam("expenseId");
        UUID id = UUID.fromString(expenseId);
        Expense expense = expensesDAO.get(id).orElseThrow();
        Collection<PaymentRequest> paymentRequests = expense.listOfPaymentRequests();
        MonetaryAmount totalPaymentRequests = paymentRequests.stream()
                .map(PaymentRequest::getAmountToPay)
                .reduce(MonetaryFunctions.sum())
                .orElse(Money.zero(Monetary.getCurrency("ZAR")));

        Map<String, Object> paymentExpense = Map.of("expense", expense, "paymentRequests", paymentRequests, "totalPaymentRequests", totalPaymentRequests);
        context.render("paymentrequest.html", paymentExpense);
    };

    public static final Handler addPaymentRequest = context -> {
        ExpenseDAO expensesDAO = ServiceRegistry.lookup(ExpenseDAO.class);
        PersonDAO personDAO = ServiceRegistry.lookup(PersonDAO.class);

        String expenseId = context.formParam("expense_id");
        String email = context.formParam("email");
        MonetaryAmount amountToPay = MoneyHelper.amountOf(Integer.parseInt(context.formParam("amount")));
        LocalDate dueDate = LocalDate.parse(context.formParam("due_date"));

        UUID id = UUID.fromString(expenseId);
        Expense expense = expensesDAO.get(id).orElseThrow();

        Person personWhoShouldPayBack = personDAO.findPersonByEmail(email).orElseThrow();

        expense.requestPayment(personWhoShouldPayBack, amountToPay, dueDate);

        context.redirect(Routes.PAYMENT_REQUEST + "?expenseId=" + expense.getId());
    };

    public static final Handler makePayment = context -> {
        ExpenseDAO expensesDAO = ServiceRegistry.lookup(ExpenseDAO.class);

        String paymentReqId = context.formParam("payment_request_id");
        String expId = context.formParam("expense_id");
        Person personLoggedIn = context.sessionAttribute(TiiCorpServer.SESSION_USER_KEY);
        Person personPaying = personLoggedIn;

        UUID paymentRequestId = UUID.fromString(paymentReqId);
        UUID expenseId = UUID.fromString(expId);

        Expense expense = expensesDAO.get(expenseId).orElseThrow();
        PaymentRequest paymentRequest = expense.listOfPaymentRequests()
                .stream()
                .filter(pr -> pr.getId().equals(paymentRequestId))
                .findFirst()
                .orElseThrow();

        expense.payPaymentRequest(paymentRequestId, personPaying, LocalDate.now());
        Expense newExpense = new Expense(personLoggedIn, expense.getDescription(), paymentRequest.getAmountToPay(), LocalDate.now());
        expensesDAO.save(newExpense);
        context.redirect(Routes.PAYMENT_REQUESTS_RECEIVED);
    };

}