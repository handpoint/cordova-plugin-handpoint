package com.handpoint.cordova.json;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.handpoint.api.shared.ConverterUtil;
import java.lang.reflect.Type;
import java.util.logging.Logger;
import org.json.JSONException;
import org.json.JSONObject;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerializersKt;

/**
 * Reads SDK option objects from JSON.
 *
 * The SDK owns its JSON format (wire names, custom serializers, default values). If the SDK has a
 * kotlinx serializer for the class, this class uses the SDK Json. If not, it uses Gson, which reads
 * the plain classes correctly. A JSON that the class cannot read throws InvalidOptionsException, so
 * that no operation starts with options that are missing or wrong.
 */
public final class SdkJson {

  private static final Gson GSON = new Gson();
  // The name of the logger that HandpointHelper uses.
  private static final Logger LOGGER = Logger.getLogger("App-Detailed-Logger");

  private SdkJson() {
  }

  /** The JSON cannot be read as the class. The message has the class and the error type, never the JSON. */
  public static final class InvalidOptionsException extends RuntimeException {
    InvalidOptionsException(Class<?> type, Throwable cause) {
      super("Cannot read " + type.getSimpleName() + ": " + cause.getClass().getSimpleName(), cause);
    }
  }

  public static <T> T fromJson(String json, Class<T> type) {
    try {
      KSerializer<Object> serializer = SerializersKt.serializerOrNull((Type) type);
      if (serializer != null) {
        return type.cast(ConverterUtil.INSTANCE.getJson().decodeFromString(serializer, json));
      }
      return GSON.fromJson(json, type);
    } catch (IllegalArgumentException | JsonParseException e) {
      // SerializationException is an IllegalArgumentException. So is a failed check of an SDK model.
      throw new InvalidOptionsException(type, e);
    }
  }

  /**
   * Reads the SDK options from the key "options" of the parameters of a JavaScript call. A missing key gives the
   * SDK defaults. Options that the SDK cannot read give a JSONException, so that the operation does not start
   * without them. The log has no option values.
   */
  public static <T> T fromParams(JSONObject params, Class<T> type) throws JSONException {
    JSONObject options = params.optJSONObject("options");
    try {
      return fromJson(options == null ? "{}" : options.toString(), type);
    } catch (InvalidOptionsException e) {
      LOGGER.severe("[getSdkOptions] " + e.getMessage());
      throw new JSONException(e.getMessage());
    }
  }
}
