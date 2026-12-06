package com.google.gson.sweng881tests;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import org.junit.Test;
import static org.junit.Assert.assertThrows;

import com.google.gson.FieldNamingPolicy;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Input domain modeling tests for Gson.toJson(Object), using Base Choice
 * Coverage.
 *
 * <p>
 * Input variables: the object to serialize (src) and the Gson configuration
 * (hidden input). Base
 * choice: non-null POJO, all fields non-null, default Gson configuration, plain
 * values. Each test
 * changes exactly one characteristic from the base choice.
 *
 * <p>
 * Expected results come from the Javadoc/docs, NOT from observed behavior.
 */
public class ToJsonInputTest {

  /** Target type: one non-null field, one nullable field, one transient field. */
  static class Account {
    String userName;
    String nickname;
    int age;
    transient String secret;

    Account(String userName, String nickname, int age, String secret) {
      this.userName = userName;
      this.nickname = nickname;
      this.age = age;
      this.secret = secret;
    }
  }

  /** Compares JSON structurally so field order does not matter. */
  private static void assertJsonEquals(String expected, String actual) {
    assertEquals(JsonParser.parseString(expected), JsonParser.parseString(actual));
  }

  // ---- Characteristic: object presence
  // --------------------------------------------

  @Test
  public void baseChoice() {
    String json = new Gson().toJson(new Account("Ann", "annie", 30, "hidden"));
    // transient field must be excluded
    assertJsonEquals("{\"userName\":\"Ann\",\"nickname\":\"annie\",\"age\":30}", json);
  }

  @Test
  public void nullSourceSerializesToJsonNull() {
    assertEquals("null", new Gson().toJson(null));
  }

  // ---- Characteristic: field value nullness x configuration
  // -------------------------

  @Test
  public void nullFieldOmittedByDefault() {
    String json = new Gson().toJson(new Account("Ann", null, 30, null));
    assertJsonEquals("{\"userName\":\"Ann\",\"age\":30}", json);
  }

  @Test
  public void nullFieldIncludedWhenSerializeNulls() {
    Gson gson = new GsonBuilder().serializeNulls().create();
    String json = gson.toJson(new Account("Ann", null, 30, null));
    assertJsonEquals("{\"userName\":\"Ann\",\"nickname\":null,\"age\":30}", json);
  }
  // ---- Characteristic: field naming policy
  // ------------------------------------------

  @Test
  public void namingPolicyLowerCaseWithUnderscores() {
    Gson gson = new GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create();
    String json = gson.toJson(new Account("Ann", "annie", 30, null));
    assertJsonEquals("{\"user_name\":\"Ann\",\"nickname\":\"annie\",\"age\":30}", json);
  }

  // ---- Characteristic: string content
  // -----------------------------------------------

  @Test
  public void htmlCharactersEscapedByDefault() {
    assertEquals("\"\\u003cb\\u003e\"", new Gson().toJson("<b>"));
  }

  @Test
  public void htmlCharactersNotEscapedWhenDisabled() {
    Gson gson = new GsonBuilder().disableHtmlEscaping().create();
    assertEquals("\"<b>\"", gson.toJson("<b>"));
  }

  @Test
  public void embeddedQuoteIsEscaped() {
    assertEquals("\"a\\\"b\"", new Gson().toJson("a\"b"));
  }

  // ---- Characteristic: special floating point values
  // --------------------------------

  @Test
  public void nanThrowsByDefault() {
    Gson gson = new Gson();
    assertThrows(IllegalArgumentException.class, () -> gson.toJson(Double.NaN));
  }

  @Test
  public void nanAllowedWhenSpecialValuesEnabled() {
    Gson gson = new GsonBuilder().serializeSpecialFloatingPointValues().create();
    assertEquals("NaN", gson.toJson(Double.NaN));
  }

  // ---- Characteristic: kind of source object
  // ----------------------------------------

  @Test
  public void primitiveWrapper() {
    assertEquals("42", new Gson().toJson(42));
  }

  @Test
  public void nonEmptyList() {
    assertEquals("[1,2,3]", new Gson().toJson(Arrays.asList(1, 2, 3)));
  }

  @Test
  public void emptyList() {
    assertEquals("[]", new Gson().toJson(Collections.emptyList()));
  }

  @Test
  public void mapWithOneEntry() {
    Map<String, Integer> map = new LinkedHashMap<>();
    map.put("a", 1);
    assertEquals("{\"a\":1}", new Gson().toJson(map));
  }

  @Test
  public void intArray() {
    assertEquals("[1,2]", new Gson().toJson(new int[] { 1, 2 }));
  }
}
