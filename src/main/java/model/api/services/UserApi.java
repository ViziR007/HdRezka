package model.api.services;

import model.api.client.ApiClient;
import model.api.dto.ApiResult;
import model.dto.UserAccount;

import java.util.LinkedHashMap;
import java.util.Map;

/** User-account endpoints of the site's API (see https://automationexercise.com/api_list). */
public class UserApi {

    private static final String CREATE_ACCOUNT = "/api/createAccount";
    private static final String DELETE_ACCOUNT = "/api/deleteAccount";
    private static final String EMAIL = "email";
    private static final String PASSWORD = "password";

    public ApiResult createAccount(UserAccount user) {
        return ApiResult.from(ApiClient.request()
                .formParams(toFormFields(user))
                .post(CREATE_ACCOUNT));
    }

    public ApiResult deleteAccount(String email, String password) {
        return ApiResult.from(ApiClient.request()
                .formParam(EMAIL, email)
                .formParam(PASSWORD, password)
                .delete(DELETE_ACCOUNT));
    }

    /** Field names exactly as the API documents them. */
    private Map<String, String> toFormFields(UserAccount user) {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("title", user.getTitle());
        fields.put("name", user.getName());
        fields.put(EMAIL, user.getEmail());
        fields.put(PASSWORD, user.getPassword());
        fields.put("birth_date", user.getBirthDay());
        fields.put("birth_month", user.getBirthMonth());
        fields.put("birth_year", user.getBirthYear());
        fields.put("firstname", user.getFirstName());
        fields.put("lastname", user.getLastName());
        fields.put("company", user.getCompany());
        fields.put("address1", user.getAddress1());
        fields.put("address2", user.getAddress2());
        fields.put("country", user.getCountry());
        fields.put("state", user.getState());
        fields.put("city", user.getCity());
        fields.put("zipcode", user.getZipcode());
        fields.put("mobile_number", user.getMobileNumber());
        return fields;
    }
}
