package com.automationexercise.data;

/**
 * Categories from the left sidebar: a top-level section (Women / Men / Kids)
 * and a sub-category inside it, with the id the site uses in its URL.
 */
public enum Category {
    WOMEN_DRESS("Women", "Dress", 1),
    WOMEN_TOPS("Women", "Tops", 2),
    WOMEN_SAREE("Women", "Saree", 7),
    MEN_TSHIRTS("Men", "Tshirts", 3),
    MEN_JEANS("Men", "Jeans", 6),
    KIDS_DRESS("Kids", "Dress", 4),
    KIDS_TOPS_AND_SHIRTS("Kids", "Tops & Shirts", 5);

    private final String section;
    private final String subCategory;
    private final int id;

    Category(String section, String subCategory, int id) {
        this.section = section;
        this.subCategory = subCategory;
        this.id = id;
    }

    public String section() {
        return section;
    }

    public String subCategory() {
        return subCategory;
    }

    public int id() {
        return id;
    }

    public String path() {
        return "/category_products/" + id;
    }

    /** Heading of the category page, e.g. "Women - Dress Products". */
    public String expectedPageTitle() {
        return section + " - " + subCategory + " Products";
    }

    /** How the product details page shows the category, e.g. "Women > Dress". */
    public String expectedDetailsCategory() {
        return section + " > " + subCategory;
    }

    @Override
    public String toString() {
        return section + " > " + subCategory;
    }
}
