package com.google.gson.sweng881tests;

import static org.junit.Assert.assertThrows;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.junit.Test;

/**
 * Input domain modeling tests for Gson.fromJson(String, Class) where the documented outcome is an
 * exception. Each test changes one characteristic from the base choice.
 */
public class FromJsonInvalidInputTest {

  static class Person {
    String name;
    int age;
  }

  @Test
  public void fieldTypeMismatchThrows() {
    Gson gson = new Gson();
    assertThrows(
        JsonSyntaxException.class,
        () -> gson.fromJson("{\"name\":\"Ann\",\"age\":\"abc\"}", Person.class));
  }

  @Test
  public void truncatedJsonThrows() {
    Gson gson = new Gson();
    assertThrows(JsonSyntaxException.class, () -> gson.fromJson("{\"name\":", Person.class));
  }

  @Test
  public void intFieldOutOfRangeThrows() {
    Gson gson = new Gson();
    // 2147483648 is Integer.MAX_VALUE + 1
    assertThrows(
        JsonSyntaxException.class,
        () -> gson.fromJson("{\"name\":\"Ann\",\"age\":2147483648}", Person.class));
  }
} 
