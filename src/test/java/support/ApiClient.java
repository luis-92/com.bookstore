package support;

import static io.restassured.RestAssured.given;

import bookstore_bdd_api.com.bookstore.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;

public class ApiClient {
    private static String token;
    private static String userId;
    private static String userName;
    private static String password;

    private static final RequestSpecification SPEC =
        new RequestSpecBuilder()
            .setBaseUri(Config.baseUrl())
            .setRelaxedHTTPSValidation()
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "application/json")
            .log(LogDetail.URI)
            .build();

    public static RequestSpecification spec() { return SPEC; }

    public static void setToken(String t) { token = t; }
    public static String token() { return token; }

    public static void setUserId(String id) { userId = id; }
    public static String userId() { return userId; }

    public static void setUserName(String u) { userName = u; }
    public static String userName() { return userName; }

    public static void setPassword(String p) { password = p; }
    public static String password() { return password; }

    public static String bearer() {
        if (token == null || token.isBlank())
            throw new IllegalStateException("Token is null/blank. Did you call authenticate()?");
        return "Bearer " + token;
    }

    public static RequestSpecification authSpec() {
        return given().spec(spec()).header("Authorization", bearer());
    }
}
