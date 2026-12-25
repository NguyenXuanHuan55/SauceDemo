package pageObjects;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.CheckoutPUI;
import pojo.Customer;

/** Checkout, step one: who the order is sent to. */
public class CheckoutInformationPO extends SauceBasePage {

    public CheckoutInformationPO(WebDriver driver) {
        super(driver);
    }

    @Step("Fill in {customer}")
    public void fillIn(Customer customer) {
        type(customer.firstName(), CheckoutPUI.FIRST_NAME);
        type(customer.lastName(), CheckoutPUI.LAST_NAME);
        type(customer.postalCode(), CheckoutPUI.POSTAL_CODE);
    }

    @Step("Continue")
    public void continueToOverview() {
        click(CheckoutPUI.CONTINUE);
    }

    @Step("Cancel")
    public void cancel() {
        click(CheckoutPUI.CANCEL);
        waitForPageTitle("Your Cart");
    }

    public String errorMessage() {
        return text(CheckoutPUI.ERROR);
    }

    public boolean isErrorShown() {
        return isShown(CheckoutPUI.ERROR);
    }

    @Step("Close the error message")
    public void closeError() {
        click(CheckoutPUI.ERROR_CLOSE);
        waitUntilGone(CheckoutPUI.ERROR);
    }

    /** What the three fields hold now. */
    public Customer typedCustomer() {
        return new Customer(property("value", CheckoutPUI.FIRST_NAME), property("value", CheckoutPUI.LAST_NAME),
                property("value", CheckoutPUI.POSTAL_CODE));
    }
}
