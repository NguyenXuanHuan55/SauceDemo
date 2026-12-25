package saucedemo.function.inventory;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
import pageObjects.ProductDetailPO;
import pojo.Account;
import pojo.Product;
import saucedemo.ShopTest;

@Epic("Shop")
@Feature("Products")
public class InventoryFunctionTest extends ShopTest {

    private static final Comparator<Product> BY_NAME = Comparator.comparing(Product::name);
    private static final Duration TIME_LIMIT = Duration.ofSeconds(3);

    private InventoryPO inventory;
    private ProductDetailPO detail;

    @BeforeMethod(alwaysRun = true)
    public void openProducts() {
        logInAs(Account.STANDARD);
        inventory = page(InventoryPO.class);
        detail = page(ProductDetailPO.class);
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "IV-001 Every product shows its name, description and price", groups = "smoke")
    public void everyProductShown() {
        verifyEquals(new HashSet<>(inventory.shownProducts()), new HashSet<>(Product.CATALOGUE), "Products of the page");
        verifyEquals(inventory.shownProducts().size(), Product.CATALOGUE.size(), "Number of products");
    }

    @Test(description = "IV-002 The products are sorted by name from A to Z at first")
    public void sortedByNameAtFirst() {
        verifyEquals(inventory.activeSort(), "Name (A to Z)", "Active sort");
        verifyEquals(inventory.sortOptions(),
                List.of("Name (A to Z)", "Name (Z to A)", "Price (low to high)", "Price (high to low)"), "Sort options");
        verifyEquals(inventory.shownProducts(), Product.CATALOGUE.stream().sorted(BY_NAME).toList(), "Order of the products");
    }

    @Test(description = "IV-003 The products are sorted by name in both directions")
    public void sortedByName() {
        inventory.sortBy("Name (Z to A)");
        verifyEquals(inventory.activeSort(), "Name (Z to A)", "Active sort");
        verifyEquals(inventory.shownProducts(), Product.CATALOGUE.stream().sorted(BY_NAME.reversed()).toList(), "Order Z to A");

        inventory.sortBy("Name (A to Z)");
        verifyEquals(inventory.shownProducts(), Product.CATALOGUE.stream().sorted(BY_NAME).toList(), "Order A to Z");
    }

    @DataProvider
    public Object[][] priceSorts() {
        return new Object[][] {
                {"Price (low to high)", Comparator.<BigDecimal>naturalOrder()},
                {"Price (high to low)", Comparator.<BigDecimal>reverseOrder()}};
    }

    @Test(description = "IV-004 The products are sorted by price in both directions", dataProvider = "priceSorts")
    public void sortedByPrice(String option, Comparator<BigDecimal> order) {
        inventory.sortBy(option);

        List<Product> shown = inventory.shownProducts();
        verifyEquals(inventory.activeSort(), option, "Active sort");
        // Two products cost the same and their order is free, so only the prices are compared
        verifyEquals(shown.stream().map(Product::price).toList(),
                Product.CATALOGUE.stream().map(Product::price).sorted(order).toList(), "Order of the prices");
        verifyEquals(new HashSet<>(shown), new HashSet<>(Product.CATALOGUE), "No product is lost by the sort");
    }

    @Test(description = "IV-005 Every product has its own picture and the picture loads")
    public void everyProductHasItsPicture() {
        verifyOwnPictures();
    }

    @DataProvider
    public Object[][] products() {
        return Product.CATALOGUE.stream().map(product -> new Object[] {product}).toArray(Object[][]::new);
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "IV-006 The name of a product opens its page with the same details", dataProvider = "products")
    public void nameOpensDetail(Product product) {
        inventory.openDetail(product);

        verifyEquals(detail.shownProduct(), product, "Product of the detail page");
    }

    @Test(description = "IV-007 The picture of a product opens its page, Back to products returns to the list")
    public void pictureOpensDetail() {
        inventory.openDetailByPicture(Product.ONESIE);
        verifyEquals(detail.shownProduct(), Product.ONESIE, "Product of the detail page");

        detail.backToProducts();
        verifyEquals(inventory.shownProducts().size(), Product.CATALOGUE.size(), "Products after coming back");
    }

    @Severity(SeverityLevel.MINOR)
    @Test(description = "IV-008 The address of a product that does not exist says so")
    public void unknownProduct() {
        inventory.openPath("/inventory-item.html?id=999");

        verifyEquals(detail.shownName(), "ITEM NOT FOUND", "Name on the page");
        verifyEquals(detail.cartBadge(), 0, "Number on the cart");
    }

    // ---- Known bugs: each test asserts the right behaviour and fails until the shop is fixed ----

    @Issue("BUG-006")
    @Test(description = "IV-009 problem_user can sort the products", groups = "knownBug")
    public void problemUserSorts() {
        switchTo(Account.PROBLEM);

        inventory.sortBy("Name (Z to A)");

        attachBugEvidence("BUG-006");
        verifyEquals(inventory.shownProducts(), Product.CATALOGUE.stream().sorted(BY_NAME.reversed()).toList(), "Order Z to A");
    }

    @Issue("BUG-007")
    @Test(description = "IV-010 visual_user sees the real prices", groups = "knownBug")
    public void visualUserSeesRealPrices() {
        switchTo(Account.VISUAL);

        attachBugEvidence("BUG-007");
        verifyEquals(new HashSet<>(inventory.shownProducts()), new HashSet<>(Product.CATALOGUE), "Products with their prices");
    }

    @Issue("BUG-008")
    @Test(description = "IV-011 problem_user sees the picture of each product", groups = "knownBug")
    public void problemUserSeesPictures() {
        switchTo(Account.PROBLEM);

        attachBugEvidence("BUG-008");
        verifyOwnPictures();
    }

    @Issue("BUG-011")
    @Severity(SeverityLevel.MINOR)
    @Test(description = "IV-012 The chosen order is kept after looking at a product", groups = "knownBug")
    public void sortKeptAfterDetail() {
        inventory.sortBy("Price (high to low)");
        List<Product> sorted = inventory.shownProducts();
        inventory.openDetail(Product.FLEECE_JACKET);

        detail.backToProducts();

        attachBugEvidence("BUG-011");
        verifyEquals(inventory.activeSort(), "Price (high to low)", "Active sort after coming back");
        verifyEquals(inventory.shownProducts(), sorted, "Order of the products after coming back");
    }

    @Issue("BUG-016")
    @Test(description = "IV-013 error_user can sort the products", groups = "knownBug")
    public void errorUserSorts() {
        switchTo(Account.ERROR);

        inventory.sortBy("Name (Z to A)");
        String message = inventory.closeSortMessage();

        attachBugEvidence("BUG-016");
        verifyEquals(message, "", "Message of the browser after sorting");
        verifyEquals(inventory.shownProducts(), Product.CATALOGUE.stream().sorted(BY_NAME.reversed()).toList(), "Order Z to A");
    }

    @Issue("BUG-019")
    @Test(description = "IV-014 The products page opens within 3 seconds for performance_glitch_user", groups = "knownBug")
    public void productsOpenInTime() {
        switchTo(Account.PERFORMANCE_GLITCH);
        inventory.openDetail(Product.ONESIE);
        detail.waitUntilOpen();

        long start = System.nanoTime();
        detail.backToProducts();
        Duration taken = Duration.ofNanos(System.nanoTime() - start);

        verifyTrue(taken.compareTo(TIME_LIMIT) <= 0, "The products page opened in " + taken.toMillis() + " ms");
    }

    private void switchTo(Account account) {
        page(MenuPO.class).logOut();
        logInAs(account);
    }

    private void verifyOwnPictures() {
        inventory.waitForPictures();
        Set<String> different = new HashSet<>(inventory.pictures());
        verifyEquals(different.size(), Product.CATALOGUE.size(), "Different pictures");
    }
}
