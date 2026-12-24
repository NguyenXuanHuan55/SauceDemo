package pageObjects;

import org.openqa.selenium.WebDriver;

import commons.BasePage;
import io.qameta.allure.Step;
import pageUIs.SauceBasePUI;

/** What every page of the shop shares: its title, the cart in the header, the footer. */
public abstract class SauceBasePage extends BasePage {

    protected SauceBasePage(WebDriver driver) {
        super(driver);
    }

    public String pageTitle() {
        return text(SauceBasePUI.PAGE_TITLE);
    }

    @Step("Wait for the page \"{title}\"")
    public void waitForPageTitle(String title) {
        waitUntil(d -> isShown(SauceBasePUI.PAGE_TITLE) && text(SauceBasePUI.PAGE_TITLE).equals(title), "the page \"" + title + "\"");
    }

    /** The number on the cart icon, 0 when the icon has no number. */
    public int cartBadge() {
        return isShown(SauceBasePUI.CART_BADGE) ? Integer.parseInt(text(SauceBasePUI.CART_BADGE)) : 0;
    }

    public boolean isCartBadgeShown() {
        return isShown(SauceBasePUI.CART_BADGE);
    }

    @Step("Open the cart")
    public void openCart() {
        click(SauceBasePUI.CART_LINK);
        waitForPageTitle("Your Cart");
    }

    public String footerText() {
        return text(SauceBasePUI.FOOTER_TEXT);
    }

    public String socialLink(String network) {
        return attribute("href", SauceBasePUI.SOCIAL_LINK, network);
    }
}
