package model.dto;

import lombok.Builder;
import lombok.Value;

/**
 * A user account the tests create for themselves. The API creates it from these values,
 * and UI checks compare the page with the same values, so the expected data is never typed twice.
 */
@Value
@Builder
public class UserAccount {
    String title;
    String name;
    String email;
    String password;
    String birthDay;
    String birthMonth;
    String birthYear;
    String firstName;
    String lastName;
    String company;
    String address1;
    String address2;
    String country;
    String state;
    String city;
    String zipcode;
    String mobileNumber;
}
