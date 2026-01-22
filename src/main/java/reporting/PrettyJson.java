package reporting;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

public class PrettyJson {

public static String prettyJson(String json) {
    try {
        ObjectMapper mapper = new ObjectMapper();
        ObjectWriter writer = mapper.writerWithDefaultPrettyPrinter();
        Object obj = mapper.readValue(json, Object.class);
        return writer.writeValueAsString(obj);
    } catch (Exception e) {
        return json; // fallback to raw if parsing fails
    }
}
}