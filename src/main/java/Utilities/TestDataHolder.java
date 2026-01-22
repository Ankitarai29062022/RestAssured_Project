package Utilities;

import java.util.ArrayList;
import java.util.List;

public class TestDataHolder {
    private static List<String> authorKeys = new ArrayList<>();

    public static void addAllAuthorKeys(List<String> keys) {
        authorKeys.addAll(keys);
    }

    public static List<String> getAllAuthorKeys() {
        return authorKeys;
        
    }
}


