package params.lib;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * Categories in the left sidebar: a section (Women / Men / Kids),
 * a sub-category inside it and the id the site uses in its URL.
 */
@Getter
@RequiredArgsConstructor
public enum CategoryEnum {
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

    /** Finds a category by the words used in feature files, e.g. "Men" and "Jeans". */
    public static CategoryEnum of(String section, String subCategory) {
        return Arrays.stream(values())
                .filter(c -> c.section.equalsIgnoreCase(section) && c.subCategory.equalsIgnoreCase(subCategory))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown category: " + section + " > " + subCategory));
    }

    /** How the product details page shows the category, e.g. "Men > Jeans". */
    public String getDisplayName() {
        return section + " > " + subCategory;
    }
}
