package saucedemo.function.cart;

import java.util.List;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import pageObjects.CartPO;
import pageObjects.InventoryPO;
import pageObjects.MenuPO;
import pageObjects.ProductDetailPO;
import pojo.Account;
import pojo.Product;
import saucedemo.ShopTest;

@Epic("Shop")
@Feature("Cart")
public class CartFunctionTest extends ShopTest {

    private InventoryPO inventory;
    private CartPO cart;

    @BeforeMethod(alwaysRun = true)
    public void openProducts() {
        logInAs(Account.STANDARD);
        inventory = page(InventoryPO.class);
        cart = page(CartPO.class);
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "CT-001 A product added to the cart is counted and its button becomes Remove", groups = "smoke")
    public void productAdded() {
        verifyFalse(inventory.isCartBadgeShown(), "An empty cart shows no number");

        inventory.addToCart(Product.BACKPACK);

        verifyEquals(inventory.cartBadge(), 1, "Number on the cart");
        verifyEquals(inventory.buttonOf(Product.BACKPACK), "Remove", "Button of the product");
        verifyEquals(inventory.buttonOf(Product.BIKE_LIGHT), "Add to cart", "Button of another product");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "CT-002 The cart lists every product added, in the order it was added, one of each")
    public void everyProductListed() {
        inventory.addToCart(Product.CATALOGUE);
        verifyEquals(inventory.cartBadge(), Product.CATALOGUE.size(), "Number on the cart");

        inventory.openCart();

        verifyEquals(cart.shownProducts(), Product.CATALOGUE, "Products of the cart");
        verifyEquals(cart.quantities(), List.of("1", "1", "1", "1", "1", "1"), "Quantities");
    }

    @Test(description = "CT-003 A product is removed from the products page")
    public void removedFromProductsPage() {
        inventory.addToCart(List.of(Product.BACKPACK, Product.ONESIE));

        inventory.remove(Product.BACKPACK);

        verifyEquals(inventory.cartBadge(), 1, "Number on the cart");
        verifyEquals(inventory.buttonOf(Product.BACKPACK), "Add to cart", "Button of the product removed");
        inventory.openCart();
        verifyEquals(cart.shownProducts(), List.of(Product.ONESIE), "Products of the cart");
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "CT-004 A product is removed from the cart page and does not come back")
    public void removedFromCartPage() {
        inventory.addToCart(List.of(Product.BACKPACK, Product.ONESIE));
        inventory.openCart();

        cart.remove(Product.ONESIE);

        verifyEquals(cart.shownProducts(), List.of(Product.BACKPACK), "Products of the cart");
        verifyEquals(cart.cartBadge(), 1, "Number on the cart");
        cart.refresh();
        cart.waitForPageTitle("Your Cart");
        verifyEquals(cart.shownProducts(), List.of(Product.BACKPACK), "Products after a refresh");
    }

    @Test(description = "CT-005 The number disappears when the last product is removed")
    public void lastProductRemoved() {
        inventory.addToCart(Product.BIKE_LIGHT);
        inventory.openCart();

        cart.remove(Product.BIKE_LIGHT);

        verifyEquals(cart.shownProducts(), List.of(), "Products of the cart");
        verifyFalse(cart.isCartBadgeShown(), "An empty cart shows no number");
    }

    @Test(description = "CT-006 A product is added and removed from its own page")
    public void addedAndRemovedFromDetail() {
        ProductDetailPO detail = page(ProductDetailPO.class);
        inventory.openDetail(Product.FLEECE_JACKET);

        detail.addToCart();
        verifyEquals(detail.cartBadge(), 1, "Number on the cart after adding");
        detail.removeFromCart();
        verifyFalse(detail.isCartBadgeShown(), "An empty cart shows no number");
    }

    @Test(description = "CT-007 Continue Shopping goes back to the products and keeps the cart")
    public void continueShoppingKeepsCart() {
        inventory.addToCart(Product.BACKPACK);
        inventory.openCart();

        cart.continueShopping();

        verifyEquals(inventory.cartBadge(), 1, "Number on the cart");
        verifyEquals(inventory.buttonOf(Product.BACKPACK), "Remove", "Button of the product of the cart");
    }

    @Test(description = "CT-008 The same user finds the cart again after logging out and in")
    public void cartKeptForSameUser() {
        inventory.addToCart(Product.BACKPACK);

        page(MenuPO.class).logOut();
        logInAs(Account.STANDARD);

        inventory.openCart();
        verifyEquals(cart.shownProducts(), List.of(Product.BACKPACK), "Products of the cart");
    }

    @Test(description = "CT-010 An empty cart opens without a product")
    public void emptyCartOpens() {
        inventory.openCart();

        verifyEquals(cart.shownProducts(), List.of(), "Products of the cart");
        verifyEquals(cart.quantities(), List.of(), "Quantities");
        verifyFalse(cart.isCartBadgeShown(), "An empty cart shows no number");
        cart.continueShopping();
        verifyEquals(inventory.shownProducts().size(), Product.CATALOGUE.size(), "Products after coming back");
    }

    // ---- Known bugs: each test asserts the right behaviour and fails until the shop is fixed ----

    @Issue("BUG-005")
    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "CT-009 The next user of the browser does not get the cart of the previous one", groups = "knownBug")
    public void cartNotSharedBetweenUsers() {
        inventory.addToCart(Product.BACKPACK);

        page(MenuPO.class).logOut();
        logInAs(Account.PERFORMANCE_GLITCH);
        inventory.openCart();

        attachBugEvidence("BUG-005");
        verifyEquals(cart.shownProducts(), List.of(), "Products in the cart of the second user");
    }

    @Issue("BUG-017")
    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "CT-011 error_user can add every product", groups = "knownBug")
    public void errorUserAddsEveryProduct() {
        switchTo(Account.ERROR);

        inventory.addToCart(Product.CATALOGUE);

        attachBugEvidence("BUG-017");
        verifyEquals(inventory.cartBadge(), Product.CATALOGUE.size(), "Number on the cart");
        Product.CATALOGUE.forEach(product -> verifyEquals(inventory.buttonOf(product), "Remove", "Button of " + product));
    }

    @Issue("BUG-018")
    @Test(description = "CT-012 error_user can remove a product from the products page", groups = "knownBug")
    public void errorUserRemovesProduct() {
        switchTo(Account.ERROR);
        inventory.addToCart(Product.BACKPACK);

        inventory.remove(Product.BACKPACK);

        attachBugEvidence("BUG-018");
        verifyEquals(inventory.buttonOf(Product.BACKPACK), "Add to cart", "Button of the product removed");
        verifyFalse(inventory.isCartBadgeShown(), "An empty cart shows no number");
    }

    private void switchTo(Account account) {
        page(MenuPO.class).logOut();
        logInAs(account);
    }
}
