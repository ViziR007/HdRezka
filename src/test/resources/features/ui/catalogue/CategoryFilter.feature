@catalogue @categoryFilter
Feature: Category filter
  As a shopper I want to filter products by category

  Background:
    Given user opens products page

  @smoke
  Scenario Outline: Category "<section> > <subCategory>" opens its own page with products
    When user selects category "<section>" "<subCategory>" in sidebar
    Then page url ends with "<url>"
    And product list "<title>" contains products
    Examples:
      | section | subCategory   | url                   | title                         |
      | Women   | Dress         | /category_products/1  | Women - Dress Products        |
      | Women   | Tops          | /category_products/2  | Women - Tops Products         |
      | Women   | Saree         | /category_products/7  | Women - Saree Products        |
      | Men     | Tshirts       | /category_products/3  | Men - Tshirts Products        |
      | Men     | Jeans         | /category_products/6  | Men - Jeans Products          |
      | Kids    | Dress         | /category_products/4  | Kids - Dress Products         |
      | Kids    | Tops & Shirts | /category_products/5  | Kids - Tops & Shirts Products |

  @regression
  Scenario: Every product in "Men > Jeans" belongs to that category
    When user selects category "Men" "Jeans" in sidebar
    Then details page of every listed product shows category "Men > Jeans"

  @regression
  Scenario: Switching category replaces the products on the page
    Given user selects category "Women" "Dress" in sidebar
    And user remembers the names of listed products
    When user selects category "Men" "Jeans" in sidebar
    Then product list "Men - Jeans Products" contains products
    And none of the remembered products is listed
