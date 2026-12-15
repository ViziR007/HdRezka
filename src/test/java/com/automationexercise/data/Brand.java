package com.automationexercise.data;

/** Brands listed in the "Brands" filter of the left sidebar. */
public enum Brand {
    POLO("Polo"),
    H_AND_M("H&M"),
    MADAME("Madame"),
    MAST_AND_HARBOUR("Mast & Harbour"),
    BABYHUG("Babyhug"),
    ALLEN_SOLLY_JUNIOR("Allen Solly Junior"),
    KOOKIE_KIDS("Kookie Kids"),
    BIBA("Biba");

    private final String displayName;

    Brand(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    /** Heading of the brand page, e.g. "Brand - Polo Products". */
    public String expectedPageTitle() {
        return "Brand - " + displayName + " Products";
    }

    @Override
    public String toString() {
        return displayName;
    }
}
