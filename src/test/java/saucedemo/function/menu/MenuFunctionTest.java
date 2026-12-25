package saucedemo.function.menu;

import java.time.Year;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import pageObjects.InventoryPO;
import pageObjects.MenuPO;
import pojo.Account;
import pojo.Product;
import saucedemo.ShopTest;

@Epic("Shop")
@Feature("Menu and footer")
public class MenuFunctionTest extends ShopTest {

    private MenuPO menu;
    private InventoryPO inventory;

    @BeforeMethod(alwaysRun = true)
    public void openProducts() {
        logInAs(Account.STANDARD);
        menu = page(MenuPO.class);
        inventory = page(InventoryPO.class);
    }

    @Test(description = "MN-001 The menu opens and closes")
    public void menuOpensAndCloses() {
        verifyFalse(menu.isOpen(), "The menu is closed at first");

        menu.open();
        verifyTrue(menu.isOpen(), "The menu is open");

        menu.close();
        verifyFalse(menu.isOpen(), "The menu is closed again");
    }

    @Test(description = "MN-002 All Items goes back to the products from the cart")
    public void allItems() {
        inventory.openCart();

        menu.goToAllItems();

        verifyEquals(inventory.shownProducts().size(), Product.CATALOGUE.size(), "Products of the page");
    }

    @Severity(SeverityLevel.MINOR)
    @Test(description = "MN-003 About leads to the site of Sauce Labs")
    public void aboutLink() {
        verifyEquals(menu.aboutLink(), "https://saucelabs.com/", "Address of About");
    }

    @Test(description = "MN-004 Reset App State empties the cart")
    public void resetEmptiesCart() {
        inventory.addToCart(Product.BACKPACK);

        menu.resetAppState();

        verifyFalse(inventory.isCartBadgeShown(), "An empty cart shows no number");
    }

    @DataProvider
    public Object[][] socialNetworks() {
        return new Object[][] {
                {"x", "https://x.com/saucelabs"},
                {"facebook", "https://www.facebook.com/saucelabs"},
                {"linkedin", "https://www.linkedin.com/company/sauce-labs/"}};
    }

    @Severity(SeverityLevel.MINOR)
    @Test(description = "MN-005 The footer leads to the social networks of Sauce Labs", dataProvider = "socialNetworks")
    public void socialLink(String network, String address) {
        verifyEquals(inventory.socialLink(network), address, "Address of " + network);
    }

    @Severity(SeverityLevel.MINOR)
    @Test(description = "MN-006 The footer shows the current year")
    public void footerYear() {
        verifyTrue(inventory.footerText().startsWith("© " + Year.now() + " Sauce Labs."), "Footer: " + inventory.footerText());
    }

    // ---- Known bug: the test asserts the right behaviour and fails until the shop is fixed ----

    @Issue("BUG-004")
    @Test(description = "MN-007 After Reset App State the products can be added again", groups = "knownBug")
    public void resetGivesButtonsBack() {
        inventory.addToCart(Product.BACKPACK);

        menu.resetAppState();

        attachBugEvidence("BUG-004");
        verifyEquals(inventory.buttonOf(Product.BACKPACK), "Add to cart", "Button of the product after the reset");
    }
}
