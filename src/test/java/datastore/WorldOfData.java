package datastore;

import lombok.Getter;
import lombok.Setter;
import model.dto.UserAccount;
import model.ui.dto.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * What one scenario remembers between its steps: a value read in a "Given" step
 * and checked in a "Then" step lives here.
 * Picocontainer creates a new instance for every scenario and passes it to every
 * step class that asks for it in its constructor, so scenarios never share data,
 * even when they run in parallel.
 */
@Getter
@Setter
public class WorldOfData {
    private final List<Product> rememberedProducts = new ArrayList<>();
    private List<String> rememberedProductNames = new ArrayList<>();
    private int expectedProductCount;
    private String searchQuery;
    /** The account created for this scenario through the API; deleted again after the scenario. */
    private UserAccount registeredUser;

    public void rememberProduct(Product product) {
        rememberedProducts.add(product);
    }

    public Product getLastRememberedProduct() {
        if (rememberedProducts.isEmpty()) {
            throw new IllegalStateException("No product was remembered in this scenario");
        }
        return rememberedProducts.get(rememberedProducts.size() - 1);
    }

    public boolean hasRegisteredUser() {
        return registeredUser != null;
    }

    public UserAccount getRegisteredUser() {
        if (registeredUser == null) {
            throw new IllegalStateException("No user was registered in this scenario: add the step 'a registered user exists' first");
        }
        return registeredUser;
    }
}
