package Utilities;



import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Utils {

    private static Properties config;

    // Load once and cache
    static {
        config = new Properties();
        try (FileInputStream fis = new FileInputStream(
                System.getProperty("user.dir") + "/src/test/resources/Properties/config.properties")) {
            config.load(fis);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Fetch value by key
    public static String loadConfig(String key) {
        return config.getProperty(key, ""); // return empty string if not found
    }
    
    
}
