package acceptance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class JsonConversionSteps {

    static class User {
        String name;
        String nickname;
        int age;
    }

    private final GsonBuilder builder = new GsonBuilder();
    private User user;
    private String jsonText;
    private User parsedUser;
    private Exception error;

    @Given("a user named {string} with nickname {string} aged {int}")
    public void aUserWithNickname(String name, String nickname, int age) {
        user = new User();
        user.name = name;
        user.nickname = nickname;
        user.age = age;
    }

    @Given("a user named {string} aged {int} without a nickname")
    public void aUserWithoutNickname(String name, int age) {
        user = new User();
        user.name = name;
        user.age = age;
    }

    @Given("Gson is configured to include null values")
    public void gsonIncludesNulls() {
        builder.serializeNulls();
    }

    @Given("the JSON text:")
    public void theJsonText(String text) {
        jsonText = text;
    }

    @When("I convert the user to JSON")
    public void convertUserToJson() {
        jsonText = builder.create().toJson(user);
    }

    @When("I parse the JSON into a user")
    public void parseJson() {
        parsedUser = builder.create().fromJson(jsonText, User.class);
    }

    @When("I try to parse the JSON into a user")
    public void tryToParseJson() {
        try {
            parsedUser = builder.create().fromJson(jsonText, User.class);
        } catch (JsonParseException e) {
            error = e;
        }
    }

    @Then("the JSON should be:")
    public void theJsonShouldBe(String expected) {
        assertEquals(JsonParser.parseString(expected), JsonParser.parseString(jsonText));
    }

    @Then("the user should be named {string} with age {int}")
    public void theUserShouldBe(String name, int age) {
        assertNotNull(parsedUser);
        assertEquals(name, parsedUser.name);
        assertEquals(age, parsedUser.age);
    }

    @Then("a JSON syntax error should be reported")
    public void aSyntaxErrorShouldBeReported() {
        assertNotNull("expected an exception but none was thrown", error);
        assertTrue(error instanceof JsonSyntaxException);
    }
}