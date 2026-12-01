package com.scytalys.qa.model;

import java.math.BigDecimal;

public record Product(String name, BigDecimal price) {

    /** Creates a product from the texts shown on the page, e.g. "Sauce Labs Onesie" and "$7.99". */
    public static Product fromDisplayedText(String name, String priceText) {
        return new Product(name.trim(), new BigDecimal(priceText.replace("$", "").trim()));
    }
}
