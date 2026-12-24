package pageObjects;

import java.time.Duration;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.MenuPUI;

public class MenuPO extends SauceBasePage {

    private static final Duration SETTLING_TIME = Duration.ofMillis(600);

    public MenuPO(WebDriver driver) {
        super(driver);
    }

    /**
     * Half a second after a page opens, and after the menu is closed, the menu hides itself. A click at that very moment opens it but
     * leaves it hidden, now and then. Nothing in the page tells that this half second is over, so the closed menu must have been there
     * for longer than that before the click.
     */
    @Step("Open the menu")
    public void open() {
        waitUntilPresentFor(SETTLING_TIME, MenuPUI.CLOSED_PANEL);
        click(MenuPUI.OPEN_BUTTON);
        visible(MenuPUI.LOGOUT);
        waitUntilStill(MenuPUI.PANEL);
    }

    @Step("Close the menu")
    public void close() {
        click(MenuPUI.CLOSE_BUTTON);
        waitUntilGone(MenuPUI.LOGOUT);
    }

    public boolean isOpen() {
        return isShown(MenuPUI.LOGOUT);
    }

    @Step("Menu > All Items")
    public void goToAllItems() {
        open();
        click(MenuPUI.ALL_ITEMS);
        waitForPageTitle("Products");
    }

    @Step("Menu > Logout")
    public void logOut() {
        open();
        click(MenuPUI.LOGOUT);
        waitForPath("/");
    }

    @Step("Menu > Reset App State")
    public void resetAppState() {
        open();
        click(MenuPUI.RESET_APP_STATE);
        close();
    }

    @Step("Menu > Dynamic Catalog > {entry}")
    public void openDynamicCatalog(String entry) {
        open();
        click(MenuPUI.DYNAMIC_CATALOG);
        click(MenuPUI.DYNAMIC_CATALOG_LINK, entry);
    }

    public String aboutLink() {
        return attribute("href", MenuPUI.ABOUT);
    }
}
