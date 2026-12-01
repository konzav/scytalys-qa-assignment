Feature: Purchase flow

    Scenario: Shopper buys the two cheapest products
        Given I am logged in as the "standard" user
        And the inventory page displays 6 products
        When I sort the products by "Price (low to high)"
        And the first product is the cheapest one
        And I add the 2 cheapest products to the cart
        And the cart badge shows "2"
        And I open the cart
        And the cart contains the selected products with their names and prices
        And I proceed to checkout
        And I submit the customer information:
            | first name | last name | postal code |
            | Jane       | Doe       | 12345       |
        And I finish the purchase
        Then I should see the order confirmation "Thank you for your order!"
