package com.scytalys.qa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;
import com.scytalys.qa.model.Product;

import java.util.List;

public class InventoryPage {

    private final Page page;
    private final ProductList productList;
    private final Locator title;
    private final Locator sortDropdown;
    private final Locator cartLink;
    private final Locator cartBadge;

    public InventoryPage(Page page) {
        this.page = page;
        productList = new ProductList(page);
        title = page.getByTestId("title");
        sortDropdown = page.getByTestId("product-sort-container");
        cartLink = page.getByTestId("shopping-cart-link");
        cartBadge = page.getByTestId("shopping-cart-badge");
    }

    public Locator title() {
        return title;
    }

    public Locator productRows() {
        return productList.rows();
    }

    public Locator cartBadge() {
        return cartBadge;
    }

    public List<Product> products() {
        return productList.products();
    }

    public void sortBy(String optionLabel) {
        sortDropdown.selectOption(new SelectOption().setLabel(optionLabel));
    }

    public void addToCart(String productName) {
        Locator productNameLabel = page.getByTestId("inventory-item-name")
                .getByText(productName, new Locator.GetByTextOptions().setExact(true));
        productList.rows().filter(new Locator.FilterOptions().setHas(productNameLabel))
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Add to cart"))
                .click();
    }

    public void openCart() {
        cartLink.click();
    }
}
