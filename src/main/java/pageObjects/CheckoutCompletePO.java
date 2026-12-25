package pageObjects;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.CheckoutPUI;

/** The page that confirms the order. */
public class CheckoutCompletePO extends SauceBasePage {

    public CheckoutCompletePO(WebDriver driver) {
        super(driver);
    }

    public String header() {
        return text(CheckoutPUI.COMPLETE_HEADER);
    }

    public String message() {
        return text(CheckoutPUI.COMPLETE_TEXT);
    }

    /** Whether the page thanks for an order, after the time a page needs to open. */
    public boolean isOrderConfirmed() {
        return appears(CheckoutPUI.COMPLETE_HEADER);
    }

    @Step("Back home")
    public void backHome() {
        click(CheckoutPUI.BACK_HOME);
        waitForPageTitle("Products");
    }

    @Step("Generate the PDF of the order")
    public void generatePdf() {
        click(CheckoutPUI.GENERATE_PDF);
    }
}
