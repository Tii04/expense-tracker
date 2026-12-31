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


@DisplayName("For the payment requests sent page")
public class PaymentRequestsSentPageTests extends WebTestRunner {
    private final WebSession session = new WebSession(PaymentRequestsSentPageTests.this);

    @Override
    protected void setupTestData() {
        PersonDAO personDAO = ServiceRegistry.lookup(PersonDAO.class);
        ExpenseDAO expenseDAO = ServiceRegistry.lookup(ExpenseDAO.class);

        Person firstTimeUser = new Person("firsttimeuser@tiicorp.co.za");
        Person student1 = new Person("student1@tiicorp.co.za");
        Person student2 = new Person("student2@tiicorp.co.za");
        Person student3 = new Person("student3@tiicorp.co.za");
        Stream.of(firstTimeUser, student1, student2, student3).forEach(personDAO::savePerson);

        Expense expense1 = new Expense(student1, "Lunch", amountOf(300), TODAY);
        expense1.requestPayment(student2, amountOf(100), TOMORROW);
        expense1.requestPayment(student3, amountOf(100), TOMORROW);
        expenseDAO.save(expense1);
    }

    @Test
    @DisplayName("when I sent no payment requests")
    void noPaymentRequests() throws IOException {
        session.openLoginPage()
                .login("firsttimeuser@tiicorp.co.za")
                .shouldBeOnExpensesPage()
                .clickOnPaymentRequestsSent()
                .shouldBeOnPaymentRequestsSentPage()
                .shouldHaveNoPaymentRequestsSent()
                .takeScreenshot("paymentrequests-sent");
    }

    @Test
    @DisplayName("when I have a few payment requests sent")
    public void havePaymentRequestsSent() throws IOException {
        session.openLoginPage()
                .login("student1@tiicorp.co.za")
                .shouldBeOnExpensesPage()
                .takeScreenshot("expenses-before")
                .clickOnPaymentRequestsSent()
                .shouldBeOnPaymentRequestsSentPage()
                .paymentRequestsSentGrandTotalShouldBe(amountOf(200))
                .takeScreenshot("paymentrequests_sent");
    }
}
