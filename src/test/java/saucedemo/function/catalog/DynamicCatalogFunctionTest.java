package saucedemo.function.catalog;

import java.util.List;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import pageObjects.DynamicCatalogPO;
import pageObjects.MenuPO;
import pojo.Account;
import pojo.Product;
import saucedemo.ShopTest;

/** Pages whose content comes late: they are read with explicit waits on what must appear, never with a pause. */
@Epic("Shop")
@Feature("Dynamic catalog")
public class DynamicCatalogFunctionTest extends ShopTest {

    private static final List<String> NAMES = Product.CATALOGUE.stream().map(Product::name).toList();

    private DynamicCatalogPO catalog;

    @BeforeMethod(alwaysRun = true)
    public void logIn() {
        logInAs(Account.STANDARD);
        catalog = page(DynamicCatalogPO.class);
    }

    @Test(description = "DC-001 Spinner: every product comes after the spinner, which goes away")
    public void productsAfterSpinner() {
        open("spinner", "Dynamic Catalog - Spinner");

        verifyEquals(catalog.productsAfterSpinner(), NAMES, "Products of the page");
        verifyFalse(catalog.isSpinnerShown(), "The spinner is gone");
    }

    @Test(description = "DC-002 Lazy load: scrolling to the end brings more products")
    public void scrollBringsMore() {
        open("lazy-load", "Dynamic Catalog - Lazy Load");
        int first = catalog.cards();

        catalog.scrollForMoreThan(first);
        int second = catalog.cards();
        catalog.scrollForMoreThan(second);

        verifyTrue(second > first && catalog.cards() > second, "Cards: " + first + ", " + second + ", " + catalog.cards());
    }

    @Test(description = "DC-003 Lazy load: a card loads its product when it is scrolled to")
    public void cardLoadsWhenSeen() {
        open("lazy-load", "Dynamic Catalog - Lazy Load");

        verifyEquals(catalog.nameOfCard(0), Product.BIKE_LIGHT.name(), "First card");
        verifyEquals(catalog.nameOfCard(5), "Sauce Labs Fleece Jacket (XS)", "Sixth card");
    }

    @Test(description = "DC-004 Slider: the product changes by itself")
    public void slideChangesByItself() {
        open("slider", "Dynamic Catalog - Slider");
        String first = catalog.slide();

        catalog.waitForSlideAfter(first);

        String next = NAMES.get((NAMES.indexOf(first) + 1) % NAMES.size());
        verifyEquals(catalog.slide(), next, "Product after " + first);
    }

    @Test(description = "DC-005 Slider: each dot shows its product")
    public void dotShowsItsProduct() {
        open("slider", "Dynamic Catalog - Slider");

        for (int i = 0; i < NAMES.size(); i++) {
            verifyEquals(catalog.slideOfDot(i), NAMES.get(i), "Product of the dot " + (i + 1));
        }
    }

    private void open(String entry, String title) {
        page(MenuPO.class).openDynamicCatalog(entry);
        catalog.waitForPageTitle(title);
    }
}
