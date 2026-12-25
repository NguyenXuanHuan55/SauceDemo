package pageObjects;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.ProductDetailPUI;
import pageUIs.ProductListPUI;
import pojo.Product;

/** The page of one product. */
public class ProductDetailPO extends ProductListPage {

    public ProductDetailPO(WebDriver driver) {
        super(driver);
    }

    public void waitUntilOpen() {
        visible(ProductDetailPUI.BACK_TO_PRODUCTS);
    }

    public Product shownProduct() {
        waitUntilOpen();
        return shownProducts().get(0);
    }

    public String shownName() {
        waitUntilOpen();
        return text(ProductListPUI.NAME);
    }

    @Step("Add the product to the cart")
    public void addToCart() {
        click(ProductDetailPUI.ADD_TO_CART);
        visible(ProductDetailPUI.REMOVE);
    }

    @Step("Remove the product from the cart")
    public void removeFromCart() {
        click(ProductDetailPUI.REMOVE);
        visible(ProductDetailPUI.ADD_TO_CART);
    }

    @Step("Back to products")
    public void backToProducts() {
        click(ProductDetailPUI.BACK_TO_PRODUCTS);
        waitForPageTitle("Products");
    }
}
