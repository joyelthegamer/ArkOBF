package com.arkobf.util;

import java.util.regex.Pattern;

public class NameUtils {

    private static final Pattern VALID_CLASS_NAME = Pattern.compile("^[a-zA-Z_$][a-zA-Z0-9_$]*$");
    private static final Pattern VALID_METHOD_NAME = Pattern.compile("^[a-zA-Z_$][a-zA-Z0-9_$]*$");
    private static final Pattern VALID_FIELD_NAME = Pattern.compile("^[a-zA-Z_$][a-zA-Z0-9_$]*$");

    public static boolean isValidClassName(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        String[] parts = name.split("/");
        for (String part : parts) {
            if (!VALID_CLASS_NAME.matcher(part).matches()) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidMethodName(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        if (name.equals("<init>") || name.equals("<clinit>")) {
            return true;
        }
        return VALID_METHOD_NAME.matcher(name).matches();
    }

    public static boolean isValidFieldName(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        return VALID_FIELD_NAME.matcher(name).matches();
    }

    public static boolean isJavaIdentifier(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        if (!Character.isJavaIdentifierStart(name.charAt(0))) {
            return false;
        }
        for (int i = 1; i < name.length(); i++) {
            if (!Character.isJavaIdentifierPart(name.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static String getSimpleClassName(String internalName) {
        int lastSlash = internalName.lastIndexOf('/');
        return lastSlash >= 0 ? internalName.substring(lastSlash + 1) : internalName;
    }

    public static String getPackageName(String internalName) {
        int lastSlash = internalName.lastIndexOf('/');
        return lastSlash >= 0 ? internalName.substring(0, lastSlash).replace('/', '.') : "";
    }

    public static String toInternalName(String className) {
        return className.replace('.', '/');
    }

    public static String toClassName(String internalName) {
        return internalName.replace('/', '.');
    }

    public static String getDescriptor(Class<?> clazz) {
        if (clazz == void.class) {
            return "V";
        } else if (clazz == boolean.class) {
            return "Z";
        } else if (clazz == byte.class) {
            return "B";
        } else if (clazz == char.class) {
            return "C";
        } else if (clazz == short.class) {
            return "S";
        } else if (clazz == int.class) {
            return "I";
        } else if (clazz == long.class) {
            return "J";
        } else if (clazz == float.class) {
            return "F";
        } else if (clazz == double.class) {
            return "D";
        } else if (clazz.isArray()) {
            return "[" + getDescriptor(clazz.getComponentType());
        } else {
            return "L" + clazz.getName().replace('.', '/') + ";";
        }
    }

    public static String getMethodDescriptor(Class<?> returnType, Class<?>... parameterTypes) {
        StringBuilder sb = new StringBuilder();
        sb.append('(');
        for (Class<?> paramType : parameterTypes) {
            sb.append(getDescriptor(paramType));
        }
        sb.append(')');
        sb.append(getDescriptor(returnType));
        return sb.toString();
    }
}
