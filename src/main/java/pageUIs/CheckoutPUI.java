package pageUIs;

/** The three pages of the checkout. */
public final class CheckoutPUI {

    // Your Information
    public static final String FIRST_NAME = "[data-test='firstName']";
    public static final String LAST_NAME = "[data-test='lastName']";
    public static final String POSTAL_CODE = "[data-test='postalCode']";
    public static final String CONTINUE = "[data-test='continue']";
    public static final String CANCEL = "[data-test='cancel']";
    public static final String ERROR = "[data-test='error']";
    public static final String ERROR_CLOSE = "[data-test='error-button']";

    // Overview
    public static final String PAYMENT = "[data-test='payment-info-value']";
    public static final String SHIPPING = "[data-test='shipping-info-value']";
    public static final String SUBTOTAL = "[data-test='subtotal-label']";
    public static final String TAX = "[data-test='tax-label']";
    public static final String TOTAL = "[data-test='total-label']";
    public static final String FINISH = "[data-test='finish']";

    // Complete
    public static final String COMPLETE_HEADER = "[data-test='complete-header']";
    public static final String COMPLETE_TEXT = "[data-test='complete-text']";
    public static final String BACK_HOME = "[data-test='back-to-products']";
    public static final String GENERATE_PDF = "[data-test='generate-pdf-order']";

    private CheckoutPUI() {
    }
}
