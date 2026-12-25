package pageObjects;

import java.util.List;

import org.openqa.selenium.WebDriver;

import io.qameta.allure.Step;
import pageUIs.DynamicCatalogPUI;

/** The three pages of the menu Dynamic Catalog: Spinner, Lazy Load and Slider. */
public class DynamicCatalogPO extends SauceBasePage {

    public DynamicCatalogPO(WebDriver driver) {
        super(driver);
    }

    // ---- Spinner ----

    @Step("Wait for the products behind the spinner")
    public List<String> productsAfterSpinner() {
        visible(DynamicCatalogPUI.SPINNER_PRODUCT_NAME);
        return texts(DynamicCatalogPUI.SPINNER_PRODUCT_NAME);
    }

    public boolean isSpinnerShown() {
        return isShown(DynamicCatalogPUI.SPINNER);
    }

    // ---- Lazy load ----

    public int cards() {
        return count(DynamicCatalogPUI.LAZY_CARD);
    }

    @Step("Scroll to the end of the list and wait for more than {before} cards")
    public void scrollForMoreThan(int before) {
        scrollTo(DynamicCatalogPUI.LAZY_END);
        waitUntil(d -> cards() > before, "more than " + before + " cards");
    }

    /** Scrolls to a card, counted from 0, and returns the name it loads. */
    @Step("Scroll to the card {index}")
    public String nameOfCard(int index) {
        scrollTo(DynamicCatalogPUI.LAZY_CARD_AT, index);
        return text(DynamicCatalogPUI.LAZY_CARD_NAME, index);
    }

    // ---- Slider ----

    public String slide() {
        return text(DynamicCatalogPUI.SLIDE_NAME);
    }

    @Step("Wait for the slider to leave \"{slide}\" by itself")
    public void waitForSlideAfter(String slide) {
        waitUntil(d -> !slide().equals(slide), "the slider to leave " + slide);
    }

    /**
     * Clicks a dot, counted from 0, and returns the product it shows. The slider moves by itself every 2 seconds: the click is made
     * right after a move, so that the next one does not come before the reading.
     */
    @Step("Choose the slide {index}")
    public String slideOfDot(int index) {
        waitForSlideAfter(slide());
        click(DynamicCatalogPUI.SLIDE_DOT, index);
        return slide();
    }
}
