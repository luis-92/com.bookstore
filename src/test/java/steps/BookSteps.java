package steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import support.ApiClient;

import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.*;

public class BookSteps {
    private final ObjectMapper mapper = new ObjectMapper();
    private String chosenIsbn;

    @When("I get the list of available books")
    public void getListOfBooks() {
        Response resp = given().spec(ApiClient.spec())
            .get("/BookStore/v1/Books")
            .then().statusCode(200).extract().response();
        AuthSteps.setLastResponse(resp);
    }
    
    @And("I choose a random ISBN from the list")
    public void chooseRandomIsbn() throws Exception {
        JsonNode root = mapper.readTree(AuthSteps.getLastResponse().asString());
        JsonNode books = root.get("books");
        assertTrue(books.isArray() && books.size() > 0, "No books found");
        List<JsonNode> list = books.findValues("isbn");
        chosenIsbn = list.get(new Random().nextInt(list.size())).asText();
        assertNotNull(chosenIsbn);
    }

    @And("I add the chosen book to my collection")
    public void addBookToCollection() {
        String body = """
            {
              "userId": "%s",
              "collectionOfIsbns": [{"isbn": "%s"}]
            }
            """.formatted(ApiClient.userId(), chosenIsbn);

        Response resp = ApiClient.authSpec()
            .body(body)
            .post("/BookStore/v1/Books")
            .andReturn();
        AuthSteps.setLastResponse(resp);
    }
    
    @And("the book should be present in my user collection")
    public void bookShouldBePresent() throws Exception {
        // Necesitamos userId. Si es null (usuario existía), obtenemos su colección
        // mediante /Account/v1/User/{userId}. Para demo, intentaremos con userId si fue creado en sesión.
        String userId = ApiClient.userId();
        assertNotNull(userId, "userId is null (created previously?). For real project, persist userId out-of-band.");

        Response resp = ApiClient.authSpec()
            .get("/Account/v1/User/" + userId)
            .then().statusCode(200).extract().response();

        JsonNode root = new ObjectMapper().readTree(resp.asString());
        boolean found = false;
        for (JsonNode b : root.get("books")) {
            if (b.get("isbn").asText().equals(chosenIsbn)) { found = true; break; }
        }
        assertTrue(found, "Chosen ISBN not found in user collection");
    }
    
    @When("I delete the chosen book from my collection")
    public void deleteBookFromCollection() {
        String body = """
            { "isbn": "%s", "userId": "%s" }
            """.formatted(chosenIsbn, ApiClient.userId());

        Response resp = ApiClient.authSpec()
            .body(body)
            .delete("/BookStore/v1/Book")
            .andReturn();
        AuthSteps.setLastResponse(resp);
    }

    @And("the book should not be present in my user collection")
    public void bookShouldNotBePresent() throws Exception {
        String userId = ApiClient.userId();
        Response resp = ApiClient.authSpec()
            .get("/Account/v1/User/" + userId)
            .then().statusCode(200).extract().response();

        JsonNode root = new ObjectMapper().readTree(resp.asString());
        boolean found = false;
        for (JsonNode b : root.get("books")) {
            if (b.get("isbn").asText().equals(chosenIsbn)) { found = true; break; }
        }
        assertFalse(found, "Chosen ISBN still present in user collection");
    }
}
