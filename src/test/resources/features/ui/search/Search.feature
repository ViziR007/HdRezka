@search
Feature: Product search
  As a shopper I want to find products by a word

  Background:
    Given user opens products page

  @smoke
  Scenario Outline: Every result for "<query>" has the word in its name
    When user searches for "<query>"
    Then product list "Searched Products" contains products
    And name of every listed product contains "<query>"
    Examples:
      | query  |
      | jeans  |
      | saree  |
      | Blue   |
      | Cotton |

  @regression
  Scenario: Search also finds products by their category, not only by name
    # "Little Girls Mr. Panda Shirt" has no "top" in its name, but sits in "Kids > Tops & Shirts".
    When user searches for "top"
    Then listed products include:
      | Blue Top                     |
      | Little Girls Mr. Panda Shirt |

  @regression
  Scenario: Search ignores letter case
    Given user searches for "jeans"
    And user remembers the names of listed products
    When user searches for "JEANS"
    Then listed products are the same as the remembered ones

  @regression
  Scenario: Search finds a product by its full name
    When user searches for "Blue Top"
    Then listed products include:
      | Blue Top |

  @regression
  Scenario: Search for a word no product has shows no results
    When user searches for "zzqqxx"
    Then no products are listed

  @regression
  Scenario: The search box keeps the query after searching
    When user searches for "jeans"
    Then search field contains "jeans"
    And page url contains "search=jeans"
