package pageUIs;

/** The menu that slides in from the left. */
public final class MenuPUI {

    public static final String OPEN_BUTTON = "#react-burger-menu-btn";
    public static final String CLOSE_BUTTON = "#react-burger-cross-btn";
    public static final String PANEL = ".bm-menu-wrap";
    public static final String CLOSED_PANEL = ".bm-menu-wrap[hidden]";
    public static final String ALL_ITEMS = "[data-test='inventory-sidebar-link']";
    public static final String ABOUT = "[data-test='about-sidebar-link']";
    public static final String LOGOUT = "[data-test='logout-sidebar-link']";
    public static final String RESET_APP_STATE = "[data-test='reset-sidebar-link']";
    public static final String DYNAMIC_CATALOG = "[data-test='dynamic-catalog-sidebar-link']";
    public static final String DYNAMIC_CATALOG_LINK = "[data-test='dynamic-catalog-%s-link']";

    private MenuPUI() {
    }
}
