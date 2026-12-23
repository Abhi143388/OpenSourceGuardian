
package OpenSourceGuardian.src.main;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonUtilsTest {

    @Test
    void shouldParseValidJson() {

        String json = """
                {
                    "name": "OpenSource Guardian",
                    "stars": 10
                }
                """;

        JsonObject object = JsonUtils.parseObject(json);

        assertEquals("OpenSource Guardian",
                JsonUtils.getString(object, "name"));

        assertEquals(10,
                JsonUtils.getInt(object, "stars"));
    }

    @Test
    void shouldReturnNullForMissingString() {

        JsonObject object = JsonUtils.parseObject("{}");

        assertNull(JsonUtils.getString(object, "name"));
    }

    @Test
    void shouldReturnZeroForMissingNumber() {

        JsonObject object = JsonUtils.parseObject("{}");

        assertEquals(0,
                JsonUtils.getInt(object, "stars"));
    }

    @Test
    void shouldRejectInvalidJson() {

        assertThrows(JsonParseException.class,
                () -> JsonUtils.parseObject("{invalid json}"));
    }

    @Test
    void shouldRejectEmptyJson() {

        assertThrows(IllegalArgumentException.class,
                () -> JsonUtils.parseObject(""));
    }
}
