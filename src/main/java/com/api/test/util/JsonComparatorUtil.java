package com.api.test.util;

import java.util.*;

public class JsonComparatorUtil {

    private List<String> differences = new ArrayList<>();

    public List<String> compare(Map<String, Object> map1, Map<String, Object> map2) {
        compareMaps(map1, map2, "");
        return differences;
    }

    private void compareMaps(Map<String, Object> map1, Map<String, Object> map2, String path) {

        // Keys present in map1
        for (String key : map1.keySet()) {
            String currentPath = path.isEmpty() ? key : path + "." + key;

            if (!map2.containsKey(key)) {
                differences.add("Missing key in Response2: " + currentPath);
                continue;
            }

            Object val1 = map1.get(key);
            Object val2 = map2.get(key);

            if (val1 instanceof Map && val2 instanceof Map) {
                compareMaps((Map<String, Object>) val1, (Map<String, Object>) val2, currentPath);

            } else if (val1 instanceof List && val2 instanceof List) {
                compareLists((List<Object>) val1, (List<Object>) val2, currentPath);

            } else {
                if (!Objects.equals(val1, val2)) {
                    differences.add("Mismatch at " + currentPath + " : " + val1 + " vs " + val2);
                }
            }
        }

        // Extra keys in map2
        for (String key : map2.keySet()) {
            if (!map1.containsKey(key)) {
                String currentPath = path.isEmpty() ? key : path + "." + key;
                differences.add("Extra key in Response2: " + currentPath);
            }
        }
    }

    private void compareLists(List<Object> list1, List<Object> list2, String path) {

        int minSize = Math.min(list1.size(), list2.size());

        for (int i = 0; i < minSize; i++) {
            Object val1 = list1.get(i);
            Object val2 = list2.get(i);

            String currentPath = path + "[" + i + "]";

            if (val1 instanceof Map && val2 instanceof Map) {
                compareMaps((Map<String, Object>) val1, (Map<String, Object>) val2, currentPath);

            } else if (!Objects.equals(val1, val2)) {
                differences.add("Mismatch at " + currentPath + " : " + val1 + " vs " + val2);
            }
        }

        if (list1.size() != list2.size()) {
            differences.add("List size mismatch at " + path + " : "
                    + list1.size() + " vs " + list2.size());
        }
    }
}
