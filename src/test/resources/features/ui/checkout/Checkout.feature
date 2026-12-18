@checkout @reference
Feature: Checkout
  As a registered shopper I want to review my order before paying,
  so that I can check the products, the total and where the order will be delivered.

  @smoke
  Scenario: Order review shows the cart products, the total and the user's delivery address
    Given a registered user exists
    And user logs in as the registered user
    And header shows the registered user is logged in
    And user opens details page of product with id 1
    When user sets quantity 2 and adds the product to cart
    And user clicks "View Cart" in cart pop-up
    And user proceeds to checkout
    Then order review shows product "Blue Top" with quantity 2 and total "Rs. 1000"
    And order total amount is "Rs. 1000"
    And delivery address is the registered user's address
    When user places the order
    Then payment form is displayed
