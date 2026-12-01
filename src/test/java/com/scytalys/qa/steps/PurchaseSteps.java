package com.scytalys.qa.steps;

import com.microsoft.playwright.Page;
import com.scytalys.qa.model.Product;
import com.scytalys.qa.pages.CartPage;
import com.scytalys.qa.pages.CheckoutCompletePage;
import com.scytalys.qa.pages.CheckoutInformationPage;
import com.scytalys.qa.pages.CheckoutOverviewPage;
import com.scytalys.qa.pages.InventoryPage;
import com.scytalys.qa.support.BrowserSession;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PurchaseSteps {

    private static final Logger log = LogManager.getLogger(PurchaseSteps.class);

    private final InventoryPage inventoryPage;
    private final CartPage cartPage;
    private final CheckoutInformationPage checkoutInformationPage;
    private final CheckoutOverviewPage checkoutOverviewPage;
    private final CheckoutCompletePage checkoutCompletePage;

    private final List<Product> selectedProducts = new ArrayList<>();

    public PurchaseSteps(BrowserSession session) {
        Page page = session.page();
        inventoryPage = new InventoryPage(page);
        cartPage = new CartPage(page);
        checkoutInformationPage = new CheckoutInformationPage(page);
        checkoutOverviewPage = new CheckoutOverviewPage(page);
        checkoutCompletePage = new CheckoutCompletePage(page);
    }

    @Then("the inventory page displays {int} products")
    public void theInventoryPageDisplaysProducts(int expectedCount) {
        log.info("Verifying the inventory page displays {} products", expectedCount);
        assertThat(inventoryPage.title()).hasText("Products");
        assertThat(inventoryPage.productRows()).hasCount(expectedCount);
    }

    @When("I sort the products by {string}")
    public void iSortTheProductsBy(String sortOption) {
        log.info("Sorting the products by '{}'", sortOption);
        inventoryPage.sortBy(sortOption);
    }

    @Then("the first product is the cheapest one")
    public void theFirstProductIsTheCheapestOne() {
        List<Product> products = inventoryPage.products();
        BigDecimal lowestPrice = products.stream().map(Product::price).min(Comparator.naturalOrder()).orElseThrow();
        Product firstProduct = products.get(0);
        log.info("Verifying the first product is the cheapest: first is '{}' at {}, lowest price is {}",
                firstProduct.name(), firstProduct.price(), lowestPrice);

        assertEquals(lowestPrice, firstProduct.price(),
                "First product '%s' should have the lowest price. Products shown: %s".formatted(firstProduct.name(), products));
    }

    @When("I add the {int} cheapest products to the cart")
    public void iAddTheCheapestProductsToTheCart(int count) {
        List<Product> cheapestProducts = inventoryPage.products().stream()
                .sorted(Comparator.comparing(Product::price))
                .limit(count)
                .toList();
        log.info("Adding the {} cheapest products to the cart: {}", count, cheapestProducts);
        cheapestProducts.forEach(product -> inventoryPage.addToCart(product.name()));
        selectedProducts.addAll(cheapestProducts);
    }

    @Then("the cart badge shows {string}")
    public void theCartBadgeShows(String expectedCount) {
        log.info("Verifying the cart badge shows '{}'", expectedCount);
        assertThat(inventoryPage.cartBadge()).hasText(expectedCount);
    }

    @When("I open the cart")
    public void iOpenTheCart() {
        log.info("Opening the cart");
        inventoryPage.openCart();
    }

    @Then("the cart contains the selected products with their names and prices")
    public void theCartContainsTheSelectedProducts() {
        log.info("Verifying the cart contains the selected products: {}", selectedProducts);
        assertThat(cartPage.productRows()).hasCount(selectedProducts.size());
        assertEquals(Set.copyOf(selectedProducts), Set.copyOf(cartPage.products()),
                "Products in the cart (name and price) should match the selected products");
    }

    @When("I proceed to checkout")
    public void iProceedToCheckout() {
        log.info("Proceeding to checkout");
        cartPage.checkout();
    }

    @When("I submit the customer information:")
    public void iSubmitTheCustomerInformation(DataTable customerInformation) {
        Map<String, String> customer = customerInformation.asMaps().get(0);
        log.info("Submitting the customer information: {}", customer);
        checkoutInformationPage.submit(customer.get("first name"), customer.get("last name"), customer.get("postal code"));
    }

    @When("I finish the purchase")
    public void iFinishThePurchase() {
        log.info("Finishing the purchase");
        checkoutOverviewPage.finish();
    }

    @Then("I should see the order confirmation {string}")
    public void iShouldSeeTheOrderConfirmation(String expectedMessage) {
        log.info("Verifying the order confirmation is '{}'", expectedMessage);
        assertThat(checkoutCompletePage.confirmationHeader()).hasText(expectedMessage);
    }
}
