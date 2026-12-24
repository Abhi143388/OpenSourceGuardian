
package OpenSourceGuardian.src.main;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;

public class JsonUtils {

    private JsonUtils() {
        // Prevent object creation.
    }

    public static JsonObject parseObject(String json) {

        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException(
                    "JSON response is empty.");
        }

        JsonElement element = JsonParser.parseString(json);

        if (!element.isJsonObject()) {
            throw new JsonParseException(
                    "Expected a JSON object.");
        }

        return element.getAsJsonObject();
    }

    public static String getString(
            JsonObject object, String key) {

        if (object == null
                || !object.has(key)
                || object.get(key).isJsonNull()) {
            return null;
        }

        JsonElement element = object.get(key);

        if (!element.isJsonPrimitive()) {
            return null;
        }

        return element.getAsString();
    }

    public static int getInt(
            JsonObject object, String key) {

        if (object == null
                || !object.has(key)
                || object.get(key).isJsonNull()) {
            return 0;
        }

        try {
            return object.get(key).getAsInt();
        } catch (RuntimeException e) {
            return 0;
        }
    }

    public static boolean hasField(
            JsonObject object, String key) {

        return object != null
                && object.has(key)
                && !object.get(key).isJsonNull();
    }
}
