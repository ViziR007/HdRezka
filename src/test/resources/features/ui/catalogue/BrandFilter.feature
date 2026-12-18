@catalogue @brandFilter
Feature: Brand filter
  As a shopper I want to filter products by brand

  Background:
    Given user opens products page

  @smoke
  Scenario Outline: Brand "<brand>" page shows as many products as its counter
    Given user remembers the product counter of brand "<brand>"
    When user selects brand "<brand>" in sidebar
    Then product list "Brand - <brand> Products" contains products
    And number of listed products equals the remembered counter
    Examples:
      | brand              |
      | Polo               |
      | H&M                |
      | Madame             |
      | Mast & Harbour     |
      | Babyhug            |
      | Allen Solly Junior |
      | Kookie Kids        |
      | Biba               |

  @regression
  Scenario: Every product on the "Mast & Harbour" page is of that brand
    When user selects brand "Mast & Harbour" in sidebar
    Then details page of every listed product shows brand "Mast & Harbour"

  @regression
  Scenario: Brand counters add up to the size of the catalogue
    Then sum of all brand counters equals number of listed products
