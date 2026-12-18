@navigation
Feature: Site navigation
  As a shopper I want to move between the main pages from the header

  @smoke
  Scenario: Home page opens with slider, filters and products
    When user opens home page
    Then slider is displayed on home page
    And category and brand filters are displayed
    And product list "Features Items" contains products

  @smoke
  Scenario: "Products" in the header opens the full catalogue
    Given user opens home page
    When user clicks on "Products" link in header
    Then page url ends with "/products"
    And product list "All Products" contains products

  @regression
  Scenario: "Cart" in the header opens an empty cart for a new visitor
    Given user opens home page
    When user clicks on "Cart" link in header
    Then page url ends with "/view_cart"
    And cart is empty

  @regression
  Scenario: "Home" in the header returns to the home page
    Given user opens products page
    When user clicks on "Home" link in header
    Then slider is displayed on home page
