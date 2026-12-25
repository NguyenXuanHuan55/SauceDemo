package pageUIs;

/** A list of products. The products page, the detail page, the cart and the overview of an order share this markup. */
public final class ProductListPUI {

    public static final String NAME = "[data-test='inventory-item-name']";
    public static final String DESCRIPTION = "[data-test='inventory-item-desc']";
    public static final String PRICE = "[data-test='inventory-item-price']";

    private static final String ROW_OF =
            "//div[@data-test='inventory-item'][.//div[@data-test='inventory-item-name' and text()=\"%s\"]]";
    public static final String NAME_OF = ROW_OF + "//div[@data-test='inventory-item-name']";
    public static final String IMAGE_OF = ROW_OF + "//a/img";
    public static final String BUTTON_OF = ROW_OF + "//button";

    private ProductListPUI() {
    }
}
