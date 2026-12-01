package com.scytalys.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.scytalys.qa.model.Product;

import java.util.ArrayList;
import java.util.List;

/** The list of product rows, which is displayed the same way on the inventory page and in the cart. */
public class ProductList {

    private final Locator rows;

    public ProductList(Page page) {
        rows = page.getByTestId("inventory-item");
    }

    public Locator rows() {
        return rows;
    }

    /** Reads name and price from each row, waiting until at least one row is shown. */
    public List<Product> products() {
        rows.first().waitFor();
        List<Product> products = new ArrayList<>();
        for (Locator row : rows.all()) {
            products.add(Product.fromDisplayedText(
                    row.getByTestId("inventory-item-name").innerText(),
                    row.getByTestId("inventory-item-price").innerText()));
        }
        return products;
    }
}
