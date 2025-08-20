package hooks;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import bookstore_bdd_api.com.bookstore.config.*;
import support.ApiClient;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class Hooks {
    private final ObjectMapper mapper = new ObjectMapper();
    private static final String PWD_REGEX =
        "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$";

    @Given("the API base URL is configured")
    public void apiBaseConfigured() {
        if (Config.baseUrl() == null || Config.baseUrl().isBlank()) {
            throw new IllegalStateException("BASE_URL is not configured");
        }
    }

    @Given("I authenticate to BookStore with valid credentials")
    public void authenticate() throws Exception {
        // 0) Credenciales desde Config (env vars > properties)
        String baseUser = Config.username();
        String pass     = Config.password();

        if (baseUser == null || baseUser.isBlank()) {
            throw new IllegalArgumentException("BOOKSTORE_USER/username no está definido.");
        }
        if (pass == null || pass.isBlank()) {
            throw new IllegalArgumentException("BOOKSTORE_PASS/password no está definido.");
        }
        if (!pass.matches(PWD_REGEX)) {
            throw new IllegalArgumentException(
                "La contraseña no cumple la política (>=8, mayús, minús, dígito y símbolo).");
        }

        // 1) Generar un userName ÚNICO para evitar 406 y obtener SIEMPRE userID
        String uniqueUser = baseUser + "-" + (System.currentTimeMillis() % 100000);

        // 2) Crear usuario (esperamos 201)
        String createBody = """
            { "userName": "%s", "password": "%s" }
        """.formatted(uniqueUser, pass);

        Response createResp = given().spec(ApiClient.spec())
            .body(createBody)
            .post("/Account/v1/User")
            .andReturn();

        if (createResp.statusCode() != 201) {
            // Si por alguna razón choca con 406 (muy poco probable con sufijo),
            // reintenta una vez con otro sufijo.
            if (createResp.statusCode() == 406) {
                uniqueUser = baseUser + "-" + (System.currentTimeMillis() % 100000) + "r";
                createBody = """
                    { "userName": "%s", "password": "%s" }
                """.formatted(uniqueUser, pass);

                createResp = given().spec(ApiClient.spec())
                    .body(createBody)
                    .post("/Account/v1/User")
                    .andReturn();
            }
        }

        if (createResp.statusCode() != 201) {
            throw new RuntimeException("User creation failed (" + createResp.statusCode() + "): " + createResp.asString());
        }

        String userId = mapper.readTree(createResp.asString()).get("userID").asText();

        // 3) General token para ESE MISMO usuario
        Response tokenResp = given().spec(ApiClient.spec())
            .body(createBody)
            .post("/Account/v1/GenerateToken")
            .then().statusCode(200).extract().response();

        JsonNode tjson = mapper.readTree(tokenResp.asString());
        String status  = tjson.path("status").asText();
        String token   = tjson.path("token").asText(null);

        if (!"Success".equalsIgnoreCase(status) || token == null) {
            throw new RuntimeException("Token generation failed: " + tokenResp.asString());
        }

        // 4) Verificación de que el token corresponde al userId
        given().spec(ApiClient.spec())
            .header("Authorization", "Bearer " + token)
            .get("/Account/v1/User/" + userId)
            .then().statusCode(200);

        // 5) Guardar TODO en ApiClient para los siguientes steps
        ApiClient.setUserName(uniqueUser);
        ApiClient.setPassword(pass);
        ApiClient.setUserId(userId);
        ApiClient.setToken(token);

        System.out.println("[AUTH OK] user= " + uniqueUser + " userId= " + userId + " tokenLen= " + token.length());
    }
}