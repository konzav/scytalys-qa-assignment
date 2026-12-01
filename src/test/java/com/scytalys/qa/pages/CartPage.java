package com.scytalys.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.scytalys.qa.model.Product;

import java.util.List;

public class CartPage {

    private final ProductList productList;
    private final Locator checkoutButton;

    public CartPage(Page page) {
        productList = new ProductList(page);
        checkoutButton = page.getByTestId("checkout");
    }

    public Locator productRows() {
        return productList.rows();
    }

    public List<Product> products() {
        return productList.products();
    }

    public void checkout() {
        checkoutButton.click();
    }
}
