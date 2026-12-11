package com.handpoint.cordova.json;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.handpoint.api.shared.ConverterUtil;
import java.lang.reflect.Type;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerializersKt;

/**
 * Reads SDK option objects from JSON.
 *
 * The SDK owns its JSON format (wire names, custom serializers, default values). If the SDK has a
 * kotlinx serializer for the class, this class uses the SDK Json. If not, it uses Gson, which reads
 * the plain classes correctly. An invalid JSON gives null, as the converter of plugin 4.14.x did.
 */
public final class SdkJson {

  private static final Gson GSON = new Gson();

  private SdkJson() {
  }

  public static <T> T fromJson(String json, Class<T> type) {
    try {
      KSerializer<Object> serializer = SerializersKt.serializerOrNull((Type) type);
      if (serializer != null) {
        return type.cast(ConverterUtil.INSTANCE.getJson().decodeFromString(serializer, json));
      }
      return GSON.fromJson(json, type);
    } catch (IllegalArgumentException | JsonParseException e) {
      // SerializationException is an IllegalArgumentException
      return null;
    }
  }
}
