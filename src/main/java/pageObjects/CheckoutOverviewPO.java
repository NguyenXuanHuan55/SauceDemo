package pageObjects;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.CheckoutPUI;

/** Checkout, step two: the order before it is placed. */
public class CheckoutOverviewPO extends ProductListPage {

    public CheckoutOverviewPO(WebDriver driver) {
        super(driver);
    }

    public String payment() {
        return text(CheckoutPUI.PAYMENT);
    }

    public String shipping() {
        return text(CheckoutPUI.SHIPPING);
    }

    public String subtotal() {
        return text(CheckoutPUI.SUBTOTAL);
    }

    public String tax() {
        return text(CheckoutPUI.TAX);
    }

    public String total() {
        return text(CheckoutPUI.TOTAL);
    }

    @Step("Cancel")
    public void cancel() {
        click(CheckoutPUI.CANCEL);
        waitForPageTitle("Products");
    }

    /** Whether the page offers to place an order, after the time a page needs to open. */
    public boolean canBeFinished() {
        return appears(CheckoutPUI.FINISH);
    }

    @Step("Finish the order")
    public void finish() {
        click(CheckoutPUI.FINISH);
    }
}
