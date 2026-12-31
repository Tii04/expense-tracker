package tiicorp.webtests;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tiicorp.model.Expense;
import tiicorp.model.Person;
import tiicorp.persistence.ExpenseDAO;
import tiicorp.persistence.PersonDAO;
import tiicorp.server.ServiceRegistry;

import java.io.IOException;
import java.util.stream.Stream;

import static tiicorp.model.DateHelper.TODAY;
import static tiicorp.model.DateHelper.TOMORROW;
import static tiicorp.model.MoneyHelper.amountOf;


@DisplayName("For the payment requests received page")
public class PaymentRequestsReceivedPageTests extends WebTestRunner {
    private final WebSession session = new WebSession(PaymentRequestsReceivedPageTests.this);

    @Override
    protected void setupTestData() {
        PersonDAO personDAO = ServiceRegistry.lookup(PersonDAO.class);
        ExpenseDAO expenseDAO = ServiceRegistry.lookup(ExpenseDAO.class);

        Person firstTimeUser = new Person("firsttimeuser@tiicorp.co.za");
        Person student1 = new Person("student1@tiicorp.co.za");
        Person student2 = new Person("student2@tiicorp.co.za");
        Stream.of(firstTimeUser, student1, student2).forEach(personDAO::savePerson);

        Expense expense1 = new Expense(student1, "Lunch", amountOf(300), TODAY);
        expense1.requestPayment(student2, amountOf(100), TOMORROW);
        Stream.of(expense1).forEach(expenseDAO::save);
    }

    @Test
    @DisplayName("when I not received any payment requests")
    void noPaymentRequestsReceived() throws IOException {
        session.openLoginPage()
                .login("firsttimeuser@tiicorp.co.za")
                .shouldBeOnExpensesPage()
                .clickOnPaymentRequestsReceived()
                .shouldBeOnPaymentRequestsReceivedPage()
                .shouldHaveNoPaymentRequestsReceived()
                .takeScreenshot("paymentrequests-received");
    }

    @Test
    @DisplayName("when I have received a few payment requests")
    public void havePaymentRequestsReceived() throws IOException {
        session.openLoginPage()
                .login("student2@tiicorp.co.za")
                .shouldBeOnExpensesPage()
                .takeScreenshot("expenses-before")
                .clickOnPaymentRequestsReceived()
                .shouldBeOnPaymentRequestsReceivedPage()
                .takeScreenshot("paymentrequests_received")
                .paymentRequestsReceivedGrandTotalShouldBe(amountOf(100))
                .takeScreenshot("paymentrequests_received");
    }

    @Test
    @DisplayName("I can pay a payment request that I received")
    public void payPaymentRequestReceived() throws IOException {
        session.openLoginPage()
                .login("student2@tiicorp.co.za")
                .shouldBeOnExpensesPage()
                .takeScreenshot("expenses-before")
                .clickOnPaymentRequestsReceived()
                .shouldBeOnPaymentRequestsReceivedPage()
                .takeScreenshot("paymentrequests_received-paid")
                .payPaymentRequest()
                .shouldBeOnPaymentRequestsReceivedPage()
                .paymentRequestsReceivedShouldBePaid()
                .takeScreenshot("paymentrequests_received-paid")
                .clickOnExpensesLinkOnPaymentRequestsReceivedPage()
                .shouldBeOnExpensesPage()
                .expensesGrandTotalShouldBe(amountOf(100))
                .takeScreenshot("paymentrequests_received");
    }
}
