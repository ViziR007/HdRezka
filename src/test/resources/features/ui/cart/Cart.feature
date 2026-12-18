@cart
Feature: Cart
  As a shopper I want to put products into the cart

  @smoke
  Scenario: A product added from the catalogue appears in the cart
    Given user opens products page
    And user remembers product number 1 in the list
    When user adds product number 1 to cart
    Then cart pop-up shows "Added!" with message "Your product has been added to cart."
    When user clicks "View Cart" in cart pop-up
    Then cart contains only the remembered products
    And remembered product has price as in the list and quantity 1 in cart

  @regression
  Scenario: Two different products both appear in the cart
    Given user opens products page
    And user remembers product number 1 in the list
    And user remembers product number 2 in the list
    When user adds product number 1 to cart
    And user clicks "Continue Shopping" in cart pop-up
    And user adds product number 2 to cart
    And user clicks "Continue Shopping" in cart pop-up
    And user clicks on "Cart" link in header
    Then cart contains only the remembered products

  @regression
  Scenario Outline: Quantity <quantity> chosen on the details page is kept in the cart
    Given user opens details page of product with id 1
    When user sets quantity <quantity> and adds the product to cart
    And user clicks "View Cart" in cart pop-up
    Then cart shows product "Blue Top" with quantity <quantity> and total "<total>"
    Examples:
      | quantity | total    |
      | 1        | Rs. 500  |
      | 4        | Rs. 2000 |
