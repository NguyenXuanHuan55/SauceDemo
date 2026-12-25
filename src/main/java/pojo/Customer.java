package pojo;

import com.fasterxml.jackson.core.type.TypeReference;

import utils.JsonUtils;

/** Who an order is sent to. */
public record Customer(String firstName, String lastName, String postalCode) {

    public static final Customer DEFAULT = JsonUtils.read("customer.json", new TypeReference<Customer>() { });
}
