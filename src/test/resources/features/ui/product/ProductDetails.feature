@product
Feature: Product details
  As a shopper I want to see everything about a product before buying it

  @smoke
  Scenario: "View Product" opens the details of that product
    Given user opens products page
    And user remembers product number 1 in the list
    When user opens details of product number 1
    Then page url contains "/product_details/"
    And details page shows the remembered product

  @regression
  Scenario: Details page shows category, availability, condition and brand
    When user opens details page of product with id 1
    Then product details are:
      | Name         | Blue Top     |
      | Category     | Women > Tops |
      | Price        | Rs. 500      |
      | Availability | In Stock     |
      | Condition    | New          |
      | Brand        | Polo         |
