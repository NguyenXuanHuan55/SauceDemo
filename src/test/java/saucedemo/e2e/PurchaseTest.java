package saucedemo.e2e;

import java.util.List;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import pageObjects.CartPO;
import pageObjects.CheckoutCompletePO;
import pageObjects.CheckoutInformationPO;
import pageObjects.CheckoutOverviewPO;
import pageObjects.InventoryPO;
import pageObjects.MenuPO;
import pageObjects.SauceBasePage;
import pojo.Account;
import pojo.Customer;
import pojo.OrderTotals;
import pojo.Product;
import saucedemo.ShopTest;

/** The way of a customer through the whole shop, from the login to the logout. */
@Epic("Shop")
@Feature("Purchase")
public class PurchaseTest extends ShopTest {

    @DataProvider
    public Object[][] customers() {
        return new Object[][] {
                {Account.STANDARD, List.of(Product.BACKPACK, Product.BOLT_T_SHIRT, Product.ONESIE)},
                {Account.PERFORMANCE_GLITCH, List.of(Product.FLEECE_JACKET)}};
    }

    @Severity(SeverityLevel.BLOCKER)
    @Test(description = "E2E-001 A customer logs in, buys products and logs out", dataProvider = "customers", groups = "smoke")
    public void customerBuysProducts(Account account, List<Product> products) {
        buy(account, products);
    }

    @Test(description = "E2E-002 A customer buys products on a phone, without scrolling sideways")
    public void customerBuysOnPhone() {
        usePhoneScreen();

        buy(Account.STANDARD, List.of(Product.BACKPACK, Product.BIKE_LIGHT));
    }

    @AfterMethod(alwaysRun = true)
    public void backToFullScreen() {
        leavePhoneScreen();
    }

    private void buy(Account account, List<Product> products) {
        logInAs(account);

        InventoryPO inventory = page(InventoryPO.class);
        verifyFitsScreen(inventory);
        inventory.sortBy("Price (low to high)");
        inventory.addToCart(products);
        verifyEquals(inventory.cartBadge(), products.size(), "Number on the cart");

        inventory.openCart();
        CartPO cart = page(CartPO.class);
        verifyEquals(cart.shownProducts(), products, "Products of the cart");
        verifyFitsScreen(cart);
        cart.checkOut();

        CheckoutInformationPO information = page(CheckoutInformationPO.class);
        information.waitForPageTitle("Checkout: Your Information");
        verifyFitsScreen(information);
        information.fillIn(Customer.DEFAULT);
        information.continueToOverview();

        CheckoutOverviewPO overview = page(CheckoutOverviewPO.class);
        overview.waitForPageTitle("Checkout: Overview");
        verifyEquals(overview.shownProducts(), products, "Products of the order");
        verifyEquals(overview.total(), "Total: $" + OrderTotals.of(products).total(), "Total of the order");
        verifyFitsScreen(overview);
        overview.finish();

        CheckoutCompletePO complete = page(CheckoutCompletePO.class);
        complete.waitForPageTitle("Checkout: Complete!");
        verifyEquals(complete.header(), "Thank you for your order!", "Confirmation");
        verifyFalse(complete.isCartBadgeShown(), "The cart is empty after the order");
        verifyFitsScreen(complete);

        page(MenuPO.class).logOut();
        verifyEquals(complete.currentPath(), "/", "Address after the logout");
    }

    private void verifyFitsScreen(SauceBasePage page) {
        verifyFalse(page.isWiderThanScreen(), "The page " + page.currentPath() + " is wider than the screen");
    }
}
