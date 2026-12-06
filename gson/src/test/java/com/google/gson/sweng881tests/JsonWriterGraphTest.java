package com.google.gson.sweng881tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.gson.FormattingStyle;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.StringWriter;
import org.junit.Test;

/**
 * Graph-based tests for the JsonWriter state machine using Edge Coverage. Nodes: EMPTY_DOCUMENT,
 * NONEMPTY_DOCUMENT, EMPTY_ARRAY, NONEMPTY_ARRAY, EMPTY_OBJECT, DANGLING_NAME, NONEMPTY_OBJECT,
 * CLOSED. Edges: writer calls. Expected results come from JSON grammar and the Javadoc, not
 * observed behavior.
 */
@SuppressWarnings("deprecation")
public class JsonWriterGraphTest {

  private interface Script {
    void run(JsonWriter w) throws IOException;
  }

  private static String write(Script s) throws IOException {
    StringWriter sw = new StringWriter();
    JsonWriter w = new JsonWriter(sw);
    s.run(w);
    return sw.toString();
  }

  private static void assertIllegalState(Script s) {
    assertThrows(IllegalStateException.class, () -> write(s));
  }

  // ---- Valid paths (edges E1-E18)
  // -----------------------------------------------

  @Test
  public void p1_emptyArrayThenClose() throws IOException {
    assertEquals(
        "[]",
        write(
            w -> {
              w.beginArray();
              w.endArray();
              w.close();
            }));
  }

  @Test
  public void p2_emptyObject() throws IOException {
    assertEquals(
        "{}",
        write(
            w -> {
              w.beginObject();
              w.endObject();
            }));
  }

  @Test
  public void p3_arrayWithValues() throws IOException {
    assertEquals(
        "[1,2]",
        write(
            w -> {
              w.beginArray();
              w.value(1);
              w.value(2);
              w.endArray();
            }));
  }

  @Test
  public void p4_nestedEmptyArrays() throws IOException {
    assertEquals(
        "[[]]",
        write(
            w -> {
              w.beginArray();
              w.beginArray();
              w.endArray();
              w.endArray();
            }));
  }

  @Test
  public void p5_arrayValueThenNestedArray() throws IOException {
    assertEquals(
        "[1,[]]",
        write(
            w -> {
              w.beginArray();
              w.value(1);
              w.beginArray();
              w.endArray();
              w.endArray();
            }));
  }

  @Test
  public void p6_objectInEmptyArray() throws IOException {
    assertEquals(
        "[{}]",
        write(
            w -> {
              w.beginArray();
              w.beginObject();
              w.endObject();
              w.endArray();
            }));
  }

  @Test
  public void p7_objectInNonEmptyArray() throws IOException {
    assertEquals(
        "[1,{}]",
        write(
            w -> {
              w.beginArray();
              w.value(1);
              w.beginObject();
              w.endObject();
              w.endArray();
            }));
  }

  @Test
  public void p8_objectWithOneMember() throws IOException {
    assertEquals(
        "{\"a\":1}",
        write(
            w -> {
              w.beginObject();
              w.name("a");
              w.value(1);
              w.endObject();
            }));
  }

  @Test
  public void p9_objectWithTwoMembers() throws IOException {
    assertEquals(
        "{\"a\":1,\"b\":2}",
        write(
            w -> {
              w.beginObject();
              w.name("a");
              w.value(1);
              w.name("b");
              w.value(2);
              w.endObject();
            }));
  }

  @Test
  public void p10_arrayAsMemberValue() throws IOException {
    assertEquals(
        "{\"a\":[]}",
        write(
            w -> {
              w.beginObject();
              w.name("a");
              w.beginArray();
              w.endArray();
              w.endObject();
            }));
  }

  @Test
  public void p11_objectAsMemberValue() throws IOException {
    assertEquals(
        "{\"a\":{}}",
        write(
            w -> {
              w.beginObject();
              w.name("a");
              w.beginObject();
              w.endObject();
              w.endObject();
            }));
  }

  // ---- Illegal transitions (edges X1-X12)
  // ---------------------------------------

  @Test
  public void x1_nameAtEmptyDocument() {
    assertIllegalState(
        w -> {
          w.name("a");
          w.value(1);
        });
  }

  @Test
  public void x2_endArrayAtEmptyDocument() {
    assertIllegalState(w -> w.endArray());
  }

  @Test
  public void x3_endObjectAtEmptyDocument() {
    assertIllegalState(w -> w.endObject());
  }

  @Test
  public void x4_nameInEmptyArray() {
    assertIllegalState(
        w -> {
          w.beginArray();
          w.name("a");
          w.value(1);
        });
  }

  @Test
  public void x5_endObjectInEmptyArray() {
    assertIllegalState(
        w -> {
          w.beginArray();
          w.endObject();
        });
  }

  @Test
  public void x6_valueInEmptyObject() {
    assertIllegalState(
        w -> {
          w.beginObject();
          w.value(1);
        });
  }

  @Test
  public void x7_endArrayInEmptyObject() {
    assertIllegalState(
        w -> {
          w.beginObject();
          w.endArray();
        });
  }

  @Test
  public void x8_nameTwiceInARow() {
    assertIllegalState(
        w -> {
          w.beginObject();
          w.name("a");
          w.name("b");
        });
  }

  @Test
  public void x9_endObjectWithDanglingName() {
    assertIllegalState(
        w -> {
          w.beginObject();
          w.name("a");
          w.endObject();
        });
  }

  @Test
  public void x10_secondTopLevelValue() {
    assertIllegalState(
        w -> {
          w.beginArray();
          w.endArray();
          w.beginObject();
        });
  }

  @Test
  public void x11_closeIncompleteDocument() {
    assertThrows(IOException.class, () -> write(w -> w.close()));
  }

  @Test
  public void x12_writeAfterClose() {
    assertIllegalState(
        w -> {
          w.beginArray();
          w.endArray();
          w.close();
          w.beginArray();
        });
  }

  @Test
  public void stringEscapingInArray() throws IOException {
    assertEquals(
        "[\"a\\\"b\\n\"]",
        write(
            w -> {
              w.beginArray();
              w.value("a\"b\n");
              w.endArray();
            }));
  }

  @Test
  public void nullAndBooleanValuesInArray() throws IOException {
    assertEquals(
        "[null,true]",
        write(
            w -> {
              w.beginArray();
              w.nullValue();
              w.value(true);
              w.endArray();
            }));
  }

  @Test
  public void prettyPrintedObject() throws IOException {
    assertEquals(
        "{\n  \"a\": 1\n}",
        write(
            w -> {
              w.setIndent("  ");
              w.beginObject();
              w.name("a");
              w.value(1);
              w.endObject();
            }));
  }

  @Test
  public void nanRejectedByDefault() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            write(
                w -> {
                  w.beginArray();
                  w.value(Double.NaN);
                }));
  }

  @Test
  public void x13_nullNameThrows() {
    assertThrows(
        NullPointerException.class,
        () ->
            write(
                w -> {
                  w.beginObject();
                  w.name(null);
                }));
  }

  @Test
  public void chainedCallsReturnSameWriter() throws IOException {
    StringWriter sw = new StringWriter();
    JsonWriter w = new JsonWriter(sw);
    assertSame(w, w.beginObject());
    assertSame(w, w.name("a"));
    assertSame(w, w.value("x"));
    assertSame(w, w.name("b"));
    assertSame(w, w.value(true));
    assertSame(w, w.name("c"));
    assertSame(w, w.value(1.5));
    assertSame(w, w.name("d"));
    assertSame(w, w.value(2L));
    assertSame(w, w.name("e"));
    assertSame(w, w.nullValue());
    assertSame(w, w.name("f"));
    assertSame(w, w.beginArray());
    assertSame(w, w.value((String) null));
    assertSame(w, w.endArray());
    assertSame(w, w.endObject());
    assertEquals(
        "{\"a\":\"x\",\"b\":true,\"c\":1.5,\"d\":2,\"e\":null,\"f\":[null]}", sw.toString());
  }

  @Test
  public void skippedNullReturnsSameWriter() throws IOException {
    StringWriter sw = new StringWriter();
    JsonWriter w = new JsonWriter(sw);
    w.setSerializeNulls(false);
    w.beginObject();
    w.name("a");
    assertSame(w, w.nullValue());
    w.endObject();
    assertEquals("{}", sw.toString());
  }

  @Test
  public void configurationGetters() {
    JsonWriter w = new JsonWriter(new StringWriter());
    assertFalse(w.isHtmlSafe());
    assertTrue(w.getSerializeNulls());
    w.setHtmlSafe(true);
    w.setSerializeNulls(false);
    assertTrue(w.isHtmlSafe());
    assertFalse(w.getSerializeNulls());
  }

  @Test
  public void prettyPrintedArray() throws IOException {
    assertEquals(
        "[\n  1,\n  2\n]",
        write(
            w -> {
              w.setIndent("  ");
              w.beginArray();
              w.value(1);
              w.value(2);
              w.endArray();
            }));
  }

  @Test
  public void spaceAfterSeparatorsWithoutNewline() throws IOException {
    assertEquals(
        "[1, 2]",
        write(
            w -> {
              w.setFormattingStyle(FormattingStyle.COMPACT.withSpaceAfterSeparators(true));
              w.beginArray();
              w.value(1);
              w.value(2);
              w.endArray();
            }));
  }

  @Test
  public void closeClosesUnderlyingWriter() throws IOException {
    boolean[] closed = {false};
    StringWriter sw =
        new StringWriter() {
          @Override
          public void close() throws IOException {
            closed[0] = true;
            super.close();
          }
        };
    JsonWriter w = new JsonWriter(sw);
    w.beginArray();
    w.endArray();
    w.close();
    assertTrue(closed[0]);
  }

  @Test
  public void boundaryAndLineSeparatorCharacters() throws IOException {
    assertEquals(
        "[\"\u0080\"]",
        write(
            w -> {
              w.beginArray();
              w.value("\u0080");
              w.endArray();
            }));
    assertEquals(
        "[\"\\u2028\\u2029\"]",
        write(
            w -> {
              w.beginArray();
              w.value("\u2028\u2029");
              w.endArray();
            }));
  }

  @Test
  public void otherValueOverloads() throws IOException {
    assertEquals(
        "[true,null,1.5,3,12.5,{\"k\":1}]",
        write(
            w -> {
              w.beginArray();
              w.value(Boolean.TRUE);
              w.value((Boolean) null);
              w.value(1.5f);
              w.value(Integer.valueOf(3));
              w.value(Double.valueOf(12.5));
              w.jsonValue("{\"k\":1}");
              w.endArray();
              w.flush();
            }));
  }

  @SuppressWarnings("serial")
  private static final class BadNumber extends Number {
    private final String text;

    BadNumber(String text) {
      this.text = text;
    }

    @Override
    public String toString() {
      return text;
    }

    @Override
    public int intValue() {
      return 0;
    }

    @Override
    public long longValue() {
      return 0;
    }

    @Override
    public float floatValue() {
      return 0;
    }

    @Override
    public double doubleValue() {
      return 0;
    }
  }

  @Test
  public void invalidNumberStringRejected() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            write(
                w -> {
                  w.beginArray();
                  w.value(new BadNumber("abc"));
                }));
  }

  @Test
  public void numberNanStringRespectsStrictness() throws IOException {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            write(
                w -> {
                  w.beginArray();
                  w.value(new BadNumber("NaN"));
                }));
    assertEquals(
        "[NaN]",
        write(
            w -> {
              w.setStrictness(Strictness.LENIENT);
              w.beginArray();
              w.value(new BadNumber("NaN"));
              w.endArray();
            }));
  }

  @Test
  public void floatNanRespectsStrictness() throws IOException {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            write(
                w -> {
                  w.beginArray();
                  w.value(Float.NaN);
                }));
    assertEquals(
        "[NaN]",
        write(
            w -> {
              w.setStrictness(Strictness.LENIENT);
              w.beginArray();
              w.value(Float.NaN);
              w.endArray();
            }));
  }

  @Test
  public void overloadsAfterNameAndChaining() throws IOException {
    StringWriter sw = new StringWriter();
    JsonWriter w = new JsonWriter(sw);
    w.beginObject();
    assertSame(w, w.name("a").value(Boolean.TRUE));
    assertSame(w, w.name("b").value(1.5f));
    assertSame(w, w.name("c").value(Integer.valueOf(3)));
    assertSame(w, w.name("d").jsonValue("[]"));
    w.endObject();
    assertEquals("{\"a\":true,\"b\":1.5,\"c\":3,\"d\":[]}", sw.toString());
  }

  @Test
  public void flushFlushesUnderlyingWriter() throws IOException {
    boolean[] flushed = {false};
    StringWriter sw =
        new StringWriter() {
          @Override
          public void flush() {
            flushed[0] = true;
          }
        };
    JsonWriter w = new JsonWriter(sw);
    w.beginArray();
    w.flush();
    assertTrue(flushed[0]);
  }

  @Test
  public void lenientAndFormattingGetters() {
    JsonWriter w = new JsonWriter(new StringWriter());
    assertFalse(w.isLenient());
    w.setLenient(true);
    assertTrue(w.isLenient());
    w.setLenient(false);
    assertFalse(w.isLenient());
    assertSame(FormattingStyle.COMPACT, w.getFormattingStyle());
    w.setIndent("  ");
    assertEquals("  ", w.getFormattingStyle().getIndent());
    w.setIndent("");
    assertSame(FormattingStyle.COMPACT, w.getFormattingStyle());
  }

  @Test
  public void nullOverloadsAndDeepNesting() throws IOException {
    assertEquals(
        "[null,null]",
        write(
            w -> {
              w.beginArray();
              w.value((Number) null);
              w.jsonValue(null);
              w.endArray();
            }));
    StringBuilder expected = new StringBuilder();
    for (int i = 0; i < 40; i++) {
      expected.append('[');
    }
    for (int i = 0; i < 40; i++) {
      expected.append(']');
    }
    assertEquals(
        expected.toString(),
        write(
            w -> {
              for (int i = 0; i < 40; i++) {
                w.beginArray();
              }
              for (int i = 0; i < 40; i++) {
                w.endArray();
              }
            }));
  }
}
