package pojo;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;

import utils.JsonUtils;

/** A product of the shop. products.json holds the whole catalogue, in the order of the ids of the shop. */
public record Product(String name, String description, BigDecimal price) {

    public static final List<Product> CATALOGUE = JsonUtils.read("products.json", new TypeReference<List<Product>>() { });

    public static final Product BIKE_LIGHT = named("Sauce Labs Bike Light");
    public static final Product BOLT_T_SHIRT = named("Sauce Labs Bolt T-Shirt");
    public static final Product ONESIE = named("Sauce Labs Onesie");
    public static final Product RED_T_SHIRT = named("Test.allTheThings() T-Shirt (Red)");
    public static final Product BACKPACK = named("Sauce Labs Backpack");
    public static final Product FLEECE_JACKET = named("Sauce Labs Fleece Jacket");

    private static Product named(String name) {
        return CATALOGUE.stream()
                .filter(product -> product.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No product " + name + " in products.json"));
    }

    @Override
    public String toString() {
        return name + " $" + price;
    }
}
