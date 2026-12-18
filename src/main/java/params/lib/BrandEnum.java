package params.lib;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/** Brands in the "Brands" filter of the left sidebar. */
@Getter
@RequiredArgsConstructor
public enum BrandEnum {
    POLO("Polo"),
    H_AND_M("H&M"),
    MADAME("Madame"),
    MAST_AND_HARBOUR("Mast & Harbour"),
    BABYHUG("Babyhug"),
    ALLEN_SOLLY_JUNIOR("Allen Solly Junior"),
    KOOKIE_KIDS("Kookie Kids"),
    BIBA("Biba");

    private final String displayName;

    /** Finds a brand by the name shown on the site, e.g. "Mast & Harbour". */
    public static BrandEnum of(String displayName) {
        return Arrays.stream(values())
                .filter(b -> b.displayName.equalsIgnoreCase(displayName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown brand: " + displayName));
    }
}
