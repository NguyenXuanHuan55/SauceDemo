package pojo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** What an order must cost: the prices of its products plus 8 % tax, rounded to the cent. */
public record OrderTotals(BigDecimal subtotal, BigDecimal tax, BigDecimal total) {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    public static OrderTotals of(List<Product> products) {
        BigDecimal subtotal = products.stream().map(Product::price).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        return new OrderTotals(subtotal, tax, subtotal.add(tax));
    }
}
