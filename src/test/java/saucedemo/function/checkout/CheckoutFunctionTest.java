package saucedemo.function.checkout;

import java.nio.file.Path;
import java.util.List;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Step;
import pageObjects.CartPO;
import pageObjects.CheckoutCompletePO;
import pageObjects.CheckoutInformationPO;
import pageObjects.CheckoutOverviewPO;
import pageObjects.InventoryPO;
import pageObjects.MenuPO;
import pojo.Account;
import pojo.Customer;
import pojo.OrderTotals;
import pojo.Product;
import saucedemo.ShopTest;
import utils.PdfUtils;

@Epic("Shop")
@Feature("Checkout")
public class CheckoutFunctionTest extends ShopTest {

    private InventoryPO inventory;
    private CartPO cart;
    private CheckoutInformationPO information;
    private CheckoutOverviewPO overview;
    private CheckoutCompletePO complete;

    @BeforeMethod(alwaysRun = true)
    public void openProducts() {
        logInAs(Account.STANDARD);
        inventory = page(InventoryPO.class);
        cart = page(CartPO.class);
        information = page(CheckoutInformationPO.class);
        overview = page(CheckoutOverviewPO.class);
        complete = page(CheckoutCompletePO.class);
    }

    @DataProvider
    public Object[][] missingInformation() {
        Customer customer = Customer.DEFAULT;
        return new Object[][] {
                {new Customer("", "", ""), "Error: First Name is required"},
                {new Customer("", customer.lastName(), customer.postalCode()), "Error: First Name is required"},
                {new Customer(customer.firstName(), "", customer.postalCode()), "Error: Last Name is required"},
                {new Customer(customer.firstName(), customer.lastName(), ""), "Error: Postal Code is required"}};
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "CK-001 The first name, the last name and the postal code are required", dataProvider = "missingInformation")
    public void missingInformationNamed(Customer customer, String message) {
        goToInformation(List.of(Product.BACKPACK));

        information.fillIn(customer);
        information.continueToOverview();

        verifyEquals(information.errorMessage(), message, "Error message");
        verifyEquals(information.pageTitle(), "Checkout: Your Information", "Page");
    }

    @Severity(SeverityLevel.MINOR)
    @Test(description = "CK-002 The error message can be closed and what was typed is kept")
    public void errorClosed() {
        Customer withoutPostalCode = new Customer("Anna", "Tester", "");
        goToInformation(List.of(Product.BACKPACK));
        information.fillIn(withoutPostalCode);
        information.continueToOverview();

        information.closeError();

        verifyFalse(information.isErrorShown(), "The error message is gone");
        verifyEquals(information.typedCustomer(), withoutPostalCode, "What was typed");
    }

    @Test(description = "CK-003 Cancel on the information page goes back to the cart, which is kept")
    public void informationCancelled() {
        goToInformation(List.of(Product.BACKPACK, Product.ONESIE));

        information.cancel();

        verifyEquals(cart.shownProducts(), List.of(Product.BACKPACK, Product.ONESIE), "Products of the cart");
    }

    @Test(description = "CK-004 The overview shows the products, the payment and the shipping")
    public void overviewShowsOrder() {
        goToOverview(List.of(Product.BACKPACK, Product.RED_T_SHIRT));

        verifyEquals(overview.shownProducts(), List.of(Product.BACKPACK, Product.RED_T_SHIRT), "Products of the order");
        verifyEquals(overview.payment(), "SauceCard #31337", "Payment");
        verifyEquals(overview.shipping(), "Free Pony Express Delivery!", "Shipping");
    }

    @DataProvider
    public Object[][] orders() {
        return new Object[][] {
                {List.of(Product.ONESIE)},
                {List.of(Product.BACKPACK, Product.BIKE_LIGHT)},
                {List.of(Product.BOLT_T_SHIRT, Product.RED_T_SHIRT, Product.FLEECE_JACKET)},
                {Product.CATALOGUE}};
    }

    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "CK-005 The total is the prices of the products plus 8 % tax, to the cent", dataProvider = "orders")
    public void totalsRight(List<Product> products) {
        goToOverview(products);

        verifyTotals(products);
    }

    @Test(description = "CK-006 Cancel on the overview goes back to the products and keeps the cart")
    public void overviewCancelled() {
        goToOverview(List.of(Product.BACKPACK));

        overview.cancel();

        verifyEquals(inventory.cartBadge(), 1, "Number on the cart");
    }

    @Severity(SeverityLevel.BLOCKER)
    @Test(description = "CK-007 A finished order is confirmed and empties the cart")
    public void orderFinished() {
        placeOrder(List.of(Product.BACKPACK));

        verifyEquals(complete.header(), "Thank you for your order!", "Header");
        verifyEquals(complete.message(),
                "Your order has been dispatched, and will arrive just as fast as the pony can get there!", "Message");
        verifyFalse(complete.isCartBadgeShown(), "An empty cart shows no number");

        complete.backHome();
        verifyEquals(inventory.buttonOf(Product.BACKPACK), "Add to cart", "Button of the product bought");
        inventory.openCart();
        verifyEquals(cart.shownProducts(), List.of(), "Products of the cart after the order");
    }

    @Test(description = "CK-008 The PDF of the order has the customer, the products and the total")
    public void orderPdf() {
        List<Product> products = List.of(Product.BACKPACK, Product.BIKE_LIGHT);
        placeOrder(products);

        Path pdf = downloadPdf();
        String text = PdfUtils.textOf(pdf);

        verifyTrue(pdf.getFileName().toString().startsWith("swag-labs-order-"), "Name of the file: " + pdf.getFileName());
        products.forEach(product -> verifyPdfHas(text, product.name()));
        verifyPdfHas(text, Customer.DEFAULT.firstName() + " " + Customer.DEFAULT.lastName());
        verifyPdfHas(text, Customer.DEFAULT.postalCode());
        verifyPdfHas(text, "$" + OrderTotals.of(products).total());
    }

    @Test(description = "CK-014 The order is kept when the overview is refreshed")
    public void overviewRefreshed() {
        List<Product> products = List.of(Product.BACKPACK, Product.ONESIE);
        goToOverview(products);

        overview.refresh();

        overview.waitForPageTitle("Checkout: Overview");
        verifyEquals(overview.shownProducts(), products, "Products of the order");
        verifyTotals(products);
        overview.finish();
        complete.waitForPageTitle("Checkout: Complete!");
    }

    @DataProvider
    public Object[][] unusualCustomers() {
        return new Object[][] {
                {"accents, apostrophe and hyphen", new Customer("José", "Müller-O'Neil", "SW1A 1AA")},
                {"50 letters", new Customer("Anna", "T".repeat(50), "75000")},
                {"HTML tags", new Customer("<b>Anna</b>", "<img src=x onerror=alert(1)>", "75000")}};
    }

    @Test(description = "CK-015 An unusual name is accepted and printed as it was typed", dataProvider = "unusualCustomers")
    public void unusualNamePrinted(String kind, Customer customer) {
        placeOrder(List.of(Product.BACKPACK), customer);
        verifyEquals(complete.header(), "Thank you for your order!", "Header");

        String text = PdfUtils.textOf(downloadPdf());

        verifyPdfHas(text, customer.firstName() + " " + customer.lastName());
        verifyPdfHas(text, customer.postalCode());
    }

    // ---- Known bugs: each test asserts the right behaviour and fails until the shop is fixed ----

    @Issue("BUG-001")
    @Test(description = "CK-009 An empty cart cannot be checked out", groups = "knownBug")
    public void emptyCartNotCheckedOut() {
        inventory.openCart();

        if (cart.isCheckoutEnabled()) {
            cart.checkOut();
        }

        attachBugEvidence("BUG-001");
        verifyEquals(cart.currentPath(), "/cart.html", "Page after Checkout with an empty cart");
    }

    @Issue("BUG-002")
    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "CK-010 The item total has two decimals for every pair of products", groups = "knownBug")
    public void itemTotalHasTwoDecimals() {
        List<Product> products = List.of(Product.BIKE_LIGHT, Product.FLEECE_JACKET);
        goToOverview(products);

        attachBugEvidence("BUG-002");
        verifyTotals(products);
    }

    @Issue("BUG-003")
    @Test(description = "CK-011 Spaces alone are not a name nor a postal code", groups = "knownBug")
    public void blankInformationRefused() {
        goToInformation(List.of(Product.BACKPACK));

        information.fillIn(new Customer(" ", " ", " "));
        information.continueToOverview();

        attachBugEvidence("BUG-003");
        verifyEquals(information.currentPath(), "/checkout-step-one.html", "Page after Continue with spaces only");
    }

    @Issue("BUG-009")
    @Test(description = "CK-012 problem_user can type a last name", groups = "knownBug")
    public void problemUserTypesLastName() {
        switchTo(Account.PROBLEM);
        goToInformation(List.of(Product.BACKPACK));

        information.fillIn(Customer.DEFAULT);

        attachBugEvidence("BUG-009");
        verifyEquals(information.typedCustomer(), Customer.DEFAULT, "What the fields hold");
    }

    @Issue("BUG-010")
    @Severity(SeverityLevel.CRITICAL)
    @Test(description = "CK-013 error_user can finish an order", groups = "knownBug")
    public void errorUserFinishesOrder() {
        switchTo(Account.ERROR);
        goToOverview(List.of(Product.BACKPACK));

        overview.finish();

        attachBugEvidence("BUG-010");
        verifyEquals(overview.currentPath(), "/checkout-complete.html", "Page after Finish");
    }

    @Issue("BUG-012")
    @Test(description = "CK-016 The overview does not open before the information is given", groups = "knownBug")
    public void overviewNeedsInformation() {
        inventory.addToCart(Product.BACKPACK);

        overview.openPath("/checkout-step-two.html");

        boolean canBeFinished = overview.canBeFinished();
        attachBugEvidence("BUG-012");
        verifyFalse(canBeFinished, "An order without a name can be finished");
    }

    @Issue("BUG-013")
    @Test(description = "CK-017 An order that was not placed is not confirmed", groups = "knownBug")
    public void confirmationNeedsOrder() {
        inventory.addToCart(Product.BACKPACK);

        complete.openPath("/checkout-complete.html");

        boolean confirmed = complete.isOrderConfirmed();
        attachBugEvidence("BUG-013");
        verifyFalse(confirmed, "The shop thanks for an order that was not placed");
    }

    @Issue("BUG-014")
    @Test(description = "CK-018 Back after an order does not offer to finish it again", groups = "knownBug")
    public void orderNotFinishedTwice() {
        placeOrder(List.of(Product.BACKPACK));

        complete.goBack();

        boolean canBeFinished = overview.canBeFinished();
        attachBugEvidence("BUG-014");
        verifyFalse(canBeFinished, "The order can be finished again");
    }

    @Issue("BUG-015")
    @Test(description = "CK-019 The PDF of the order prints a Vietnamese name", groups = "knownBug")
    public void vietnameseNamePrinted() {
        placeOrder(List.of(Product.BACKPACK), new Customer("Nguyễn Văn", "Đức", "75000"));

        Path pdf = downloadPdf();

        attachBugEvidence("BUG-015", PdfUtils.pictureOf(pdf));
        verifyPdfHas(PdfUtils.textOf(pdf), "Nguyễn Văn Đức");
    }

    // ---- Steps the tests share ----

    private void switchTo(Account account) {
        page(MenuPO.class).logOut();
        logInAs(account);
    }

    @Step("Put {products} in the cart and go to the information page")
    private void goToInformation(List<Product> products) {
        inventory.addToCart(products);
        inventory.openCart();
        cart.checkOut();
        information.waitForPageTitle("Checkout: Your Information");
    }

    private void goToOverview(List<Product> products) {
        goToOverview(products, Customer.DEFAULT);
    }

    @Step("Go to the overview of an order of {products}")
    private void goToOverview(List<Product> products, Customer customer) {
        goToInformation(products);
        information.fillIn(customer);
        information.continueToOverview();
        overview.waitForPageTitle("Checkout: Overview");
    }

    private void placeOrder(List<Product> products) {
        placeOrder(products, Customer.DEFAULT);
    }

    private void placeOrder(List<Product> products, Customer customer) {
        goToOverview(products, customer);
        overview.finish();
        complete.waitForPageTitle("Checkout: Complete!");
    }

    private Path downloadPdf() {
        List<Path> before = PdfUtils.pdfsIn(downloadFolder);
        complete.generatePdf();
        return PdfUtils.waitForNewPdf(downloadFolder, before);
    }

    private void verifyTotals(List<Product> products) {
        OrderTotals expected = OrderTotals.of(products);
        verifyEquals(overview.subtotal(), "Item total: $" + expected.subtotal(), "Item total");
        verifyEquals(overview.tax(), "Tax: $" + expected.tax(), "Tax");
        verifyEquals(overview.total(), "Total: $" + expected.total(), "Total");
    }

    private void verifyPdfHas(String text, String expected) {
        verifyTrue(text.contains(expected), "The PDF has \"" + expected + "\". Its text: " + text);
    }
}
