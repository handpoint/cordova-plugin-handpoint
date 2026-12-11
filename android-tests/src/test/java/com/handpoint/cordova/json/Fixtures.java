package com.handpoint.cordova.json;

import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Reads the option payloads that hipos-app sends. */
final class Fixtures {

  private Fixtures() {
  }

  static String read(String name) throws IOException {
    try (InputStream in = Fixtures.class.getResourceAsStream("/fixtures/" + name)) {
      assertNotNull("missing fixture " + name, in);
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}
