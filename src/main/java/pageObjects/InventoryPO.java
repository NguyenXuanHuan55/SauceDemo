package pageObjects;

import java.util.List;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.InventoryPUI;
import pageUIs.ProductListPUI;
import pojo.Product;

/** The products page. */
public class InventoryPO extends ProductListPage {

    public InventoryPO(WebDriver driver) {
        super(driver);
    }

    @Step("Sort the products by \"{option}\"")
    public void sortBy(String option) {
        selectByText(option, InventoryPUI.SORT);
    }

    /** The message error_user gets from the browser after sorting, an empty text when there is none. */
    @Step("Close the message of the browser, if there is one")
    public String closeSortMessage() {
        return closeAlert();
    }

    public String activeSort() {
        return text(InventoryPUI.ACTIVE_SORT);
    }

    public List<String> sortOptions() {
        return optionsOf(InventoryPUI.SORT);
    }

    @Step("Add {product} to the cart")
    public void addToCart(Product product) {
        clickButtonOf(product, "Add to cart");
    }

    public void addToCart(List<Product> products) {
        products.forEach(this::addToCart);
    }

    @Step("Open {product} by its picture")
    public void openDetailByPicture(Product product) {
        click(ProductListPUI.IMAGE_OF, product.name());
    }

    /** The address of the picture of each product. */
    public List<String> pictures() {
        return properties("src", InventoryPUI.IMAGE);
    }

    /** Waits until every picture is downloaded, a broken one has no width. */
    public void waitForPictures() {
        waitUntil(d -> properties("naturalWidth", InventoryPUI.IMAGE).stream().noneMatch("0"::equals), "every picture to load");
    }
}
