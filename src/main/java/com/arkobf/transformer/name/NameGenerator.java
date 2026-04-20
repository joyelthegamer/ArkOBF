package com.arkobf.transformer.name;

import com.arkobf.util.RandomUtils;

import java.util.HashMap;
import java.util.Map;

public class NameGenerator {
    private final Map<String, Integer> classNameCounters;
    private final Map<String, Integer> methodNameCounters;
    private final Map<String, Integer> fieldNameCounters;

    private static final String[] CLASS_PREFIXES = {
        "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t"
    };

    private static final String[] METHOD_NAMES = {
        "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t"
    };

    private static final String[] FIELD_NAMES = {
        "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t"
    };

    public NameGenerator() {
        this.classNameCounters = new HashMap<>();
        this.methodNameCounters = new HashMap<>();
        this.fieldNameCounters = new HashMap<>();
    }

    public String generateClassName() {
        String prefix = CLASS_PREFIXES[RandomUtils.nextInt(CLASS_PREFIXES.length)];
        int count = classNameCounters.getOrDefault(prefix, 0);
        classNameCounters.put(prefix, count + 1);
        
        if (count == 0) {
            return prefix;
        } else {
            return prefix + count;
        }
    }

    public String generateMethodName() {
        return METHOD_NAMES[RandomUtils.nextInt(METHOD_NAMES.length)];
    }

    public String generateFieldName() {
        return FIELD_NAMES[RandomUtils.nextInt(FIELD_NAMES.length)];
    }

    public String generatePackageName() {
        return "a/b/c";
    }
}
