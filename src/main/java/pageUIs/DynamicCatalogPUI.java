package pageUIs;

/** The three pages of the menu Dynamic Catalog, whose content comes late or changes by itself. */
public final class DynamicCatalogPUI {

    // Spinner
    public static final String SPINNER = "[data-test='dynamic-catalog-spinner']";
    public static final String SPINNER_PRODUCT_NAME = "[data-test='dynamic-catalog-spinner-grid'] .dynamic_catalog_card_name";

    // Lazy load
    public static final String LAZY_CARD = "[data-test='dynamic-catalog-lazy-load-container'] .dynamic_catalog_card";
    public static final String LAZY_CARD_NAME = "[data-test='lazy-load-item-%s-name']";
    public static final String LAZY_CARD_AT = "[data-test='lazy-load-item-%s']";
    public static final String LAZY_END = "[data-test='dynamic-catalog-lazy-load-sentinel']";

    // Slider
    public static final String SLIDE_NAME = "[data-test='dynamic-catalog-slider-item-name']";
    public static final String SLIDE_DOT = "[data-test='dynamic-catalog-slider-dot-%s']";

    private DynamicCatalogPUI() {
    }
}
