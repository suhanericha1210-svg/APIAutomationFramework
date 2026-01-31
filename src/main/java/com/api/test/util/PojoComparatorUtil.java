package com.api.test.util;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PojoComparatorUtil {

    //Uses Reflection

    public static List<String> compare(Object obj1, Object obj2) throws IllegalAccessException {
        List<String> differences = new ArrayList<>();
        compareRecursively(obj1, obj2, "", differences);
        return differences;
    }

    private static void compareRecursively(Object o1, Object o2,
                                           String path,
                                           List<String> diffs) throws IllegalAccessException {

        if (o1 == null && o2 == null) {
            return;
        }

        if (o1 == null || o2 == null) {
            diffs.add("Null mismatch at " + path + " : " + o1 + " vs " + o2);
            return;
        }

        Class<?> clazz = o1.getClass();

        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);

            Object val1 = field.get(o1);
            Object val2 = field.get(o2);

            String currentPath = path.isEmpty()
                    ? field.getName()
                    : path + "." + field.getName();

            if (isSimpleType(field.getType())) {

                if (!Objects.equals(val1, val2)) {
                    diffs.add("Mismatch at " + currentPath +
                            " : " + val1 + " vs " + val2);
                }

            } else {
                compareRecursively(val1, val2, currentPath, diffs);
            }
        }
    }

    private static boolean isSimpleType(Class<?> type) {
        return type.isPrimitive()
                || type == String.class
                || Number.class.isAssignableFrom(type)
                || type == Boolean.class
                || type == Character.class;
    }
}

