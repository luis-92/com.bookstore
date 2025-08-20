package steps;

import io.cucumber.java.en.Then;
import io.restassured.response.Response;

import static org.junit.Assert.assertNotNull;
import static org.testng.Assert.assertEquals;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


public class AuthSteps {
	 public static ThreadLocal<Response> lastResponse = new ThreadLocal<>();

	    public static void setLastResponse(Response r) { lastResponse.set(r); }
	    public static Response getLastResponse() { return lastResponse.get(); }

	    @Then("the response status should be {int}")
	    public void responseStatusShouldBe(int expected) {
	        Response resp = getLastResponse();
	        assertNotNull("No hay respuesta almacenada (¿olvidaste llamar AuthSteps.setLastResponse(resp) en el step anterior?)", resp);
	        int actual = resp.getStatusCode();
	        String body = safeBody(resp);

	        // Mensaje de error con cuerpo JSON parseado (code / message) si existen
	        String enriched = enrichMessage(body);

	        System.out.println("[DEBUG] Status obtenido: " + actual);
	        System.out.println("[DEBUG] Content-Type: " + resp.getContentType());
	        System.out.println("[DEBUG] Body (compacto): " + body);

	        assertEquals(actual, expected,
	            "Unexpected HTTP status. Expected " + expected + " but got " + actual + ". " + enriched);
	    }

	    private String safeBody(Response resp) {
	        try {
	            String s = resp.asString();
	            // evitar logs gigantes
	            if (s != null && s.length() > 2000) s = s.substring(0, 2000) + "...(truncated)";
	            return s;
	        } catch (Exception e) {
	            return "<no-body>";
	        }
	    }

	    private String enrichMessage(String body) {
	        try {
	            if (body == null || body.isBlank()) return "(empty body)";
	            JsonNode json = new ObjectMapper().readTree(body);
	            String code = json.has("code") ? json.get("code").asText() : "n/a";
	            String msg  = json.has("message") ? json.get("message").asText() : "n/a";
	            return "API error code=" + code + ", message=" + msg;
	        } catch (Exception ignore) {
	            return "(non-JSON body)";
	        }
	    }
}