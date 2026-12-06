package com.google.gson.sweng881tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

/**
 * Input domain modeling tests for Gson.fromJson(String, Class), using Base Choice Coverage. Base
 * choice: well-formed object, all fields present, types match, in-range numbers. Each row below
 * changes exactly one characteristic from the base choice.
 *
 * <p>Expected results come from the Javadoc/docs, NOT from observed behavior.
 */
@RunWith(Parameterized.class)
public class FromJsonInputTest {

  /** Simple target type used as the base-choice class (POJO with implicit no-arg constructor). */
  static class Person {
    String name;
    int age;

    Person() {}

    Person(String name, int age) {
      this.name = name;
      this.age = age;
    }

    @Override
    public boolean equals(Object o) {
      if (!(o instanceof Person)) {
        return false;
      }
      Person p = (Person) o;
      return age == p.age && Objects.equals(name, p.name);
    }

    @Override
    public int hashCode() {
      return Objects.hash(name, age);
    }

    @Override
    public String toString() {
      return "Person[" + name + "," + age + "]";
    }
  }

  // ---- Part 1: parameterized cases that should return a value -------------------------

  @Parameter(0)
  public String id;

  @Parameter(1)
  public String json;

  @Parameter(2)
  public Person expected;

  @Parameters(name = "{0}")
  public static Collection<Object[]> successCases() {
    return Arrays.asList(
        new Object[][] {
          {"BASE well-formed, all fields", "{\"name\":\"Ann\",\"age\":30}", new Person("Ann", 30)},
          {"missing field -> default", "{\"name\":\"Ann\"}", new Person("Ann", 0)},
          {
            "extra unknown field ignored",
            "{\"name\":\"Ann\",\"age\":30,\"zzz\":1}",
            new Person("Ann", 30)
          },
          {"null json string -> null", null, null},
          {"empty json string -> null", "", null},
        });
  }

  @Test
  public void returnsExpectedValue() {
    Gson gson = new Gson();
    Person actual = gson.fromJson(json, Person.class);
    if (expected == null) {
      assertNull(id, actual);
    } else {
      assertEquals(id, expected, actual);
    }
  }
}
