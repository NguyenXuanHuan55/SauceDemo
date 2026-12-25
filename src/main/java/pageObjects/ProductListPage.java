package pageObjects;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.ProductListPUI;
import pojo.Product;

/** A page that lists products: the products page, the detail page, the cart and the overview of an order. */
public abstract class ProductListPage extends SauceBasePage {

    protected ProductListPage(WebDriver driver) {
        super(driver);
    }

    /** The products as the page shows them, in the order of the page. */
    public List<Product> shownProducts() {
        List<String> names = texts(ProductListPUI.NAME);
        List<String> descriptions = texts(ProductListPUI.DESCRIPTION);
        List<String> prices = texts(ProductListPUI.PRICE);
        return IntStream.range(0, names.size())
                .mapToObj(i -> new Product(names.get(i), descriptions.get(i), new BigDecimal(prices.get(i).replace("$", ""))))
                .toList();
    }

    @Step("Open {product}")
    public void openDetail(Product product) {
        click(ProductListPUI.NAME_OF, product.name());
    }

    @Step("Remove {product}")
    public void remove(Product product) {
        clickButtonOf(product, "Remove");
    }

    /** The label of the button of a product, "Add to cart" or "Remove". */
    public String buttonOf(Product product) {
        return text(ProductListPUI.BUTTON_OF, product.name());
    }

    protected void clickButtonOf(Product product, String expectedLabel) {
        String label = buttonOf(product);
        if (!label.equals(expectedLabel)) {
            throw new IllegalStateException("The button of " + product + " says '" + label + "', not '" + expectedLabel + "'");
        }
        click(ProductListPUI.BUTTON_OF, product.name());
    }
}
