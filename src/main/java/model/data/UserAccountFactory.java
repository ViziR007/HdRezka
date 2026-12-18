package model.data;

import model.dto.UserAccount;

import java.util.UUID;

/**
 * Builds a new, unique user for every call. A unique e-mail lets scenarios run in parallel
 * and run again after a failed clean-up without "email already exists" errors.
 */
public final class UserAccountFactory {

    private UserAccountFactory() {
    }

    public static UserAccount newUser() {
        String uniquePart = UUID.randomUUID().toString().substring(0, 8);
        return UserAccount.builder()
                .title("Mr")
                .name("Autotest " + uniquePart)
                // example.com is reserved for examples, so no real mailbox ever gets these addresses.
                .email("autotest." + uniquePart + "@example.com")
                .password("Pw-" + UUID.randomUUID())
                .birthDay("15")
                .birthMonth("6")
                .birthYear("1990")
                .firstName("Taras")
                .lastName("Tester")
                .company("QA Studio")
                .address1("12 Test Street")
                .address2("Flat 3")
                .country("Canada")
                .state("Ontario")
                .city("Toronto")
                .zipcode("M5V 2T6")
                .mobileNumber("+15550100")
                .build();
    }
}
