package za.co.tiicorp.server;

import za.co.tiicorp.controller.*;

import static io.javalin.apibuilder.ApiBuilder.get;
import static io.javalin.apibuilder.ApiBuilder.post;

public class Routes {
    public static final String LOGIN_PAGE = "/";
    public static final String LOGIN_ACTION = "/login.action";
    public static final String LOGOUT = "/logout";
    public static final String EXPENSES = "/expenses";
    public static final String PAYMENT_REQUESTS_RECEIVED = "/paymentrequests_received";
    public static final String PAYMENT_REQUESTS_SENT = "/paymentrequests_sent";
    public static final String PAYMENT_REQUEST = "/paymentrequest";
    public static final String PAYMENT_REQUEST_ACTION = "/paymentrequest.action";
    public static final String PAYMENT_ACTION = "/payment.action";
    public static final String EXPENSE_ACTION = "/expense.action";
    public static final String NEW_EXPENSES = "/newexpense";

    public static void configure(TiiCorp server) {
        server.routes(() -> {
            post(LOGIN_ACTION,  PersonController.login);
            post(EXPENSE_ACTION, ExpensesController.addExpense);
            post(PAYMENT_REQUEST_ACTION, ExpensesController.addPaymentRequest);
            post(PAYMENT_ACTION, ExpensesController.makePayment);
            get(LOGOUT,         PersonController.logout);
            get(EXPENSES,           ExpensesController.view);
            get(NEW_EXPENSES, ExpensesController.viewNewExpenseForm);
            get(PAYMENT_REQUEST, ExpensesController.paymentRequest);
            get(PAYMENT_REQUESTS_SENT, ExpensesController.paymentRequestsSent);
            get(PAYMENT_REQUESTS_RECEIVED, ExpensesController.paymentRequestsReceived);
        });
    }
}
