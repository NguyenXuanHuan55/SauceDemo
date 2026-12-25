package pageObjects;

import java.util.List;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.CartPUI;

public class CartPO extends ProductListPage {

    public CartPO(WebDriver driver) {
        super(driver);
    }

    public List<String> quantities() {
        return texts(CartPUI.QUANTITY);
    }

    @Step("Continue shopping")
    public void continueShopping() {
        click(CartPUI.CONTINUE_SHOPPING);
        waitForPageTitle("Products");
    }

    public boolean isCheckoutEnabled() {
        return visible(CartPUI.CHECKOUT).isEnabled();
    }

    @Step("Check out")
    public void checkOut() {
        click(CartPUI.CHECKOUT);
    }
}
