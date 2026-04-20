package com.arkobf.test;

import com.arkobf.config.ObfuscationConfig;
import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.TransformerRegistry;
import com.arkobf.transformer.name.ClassNameObfuscator;
import com.arkobf.transformer.name.MethodNameObfuscator;
import com.arkobf.transformer.name.FieldNameObfuscator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.ClassNode;

import static org.junit.jupiter.api.Assertions.*;

public class TransformerTest {
    private TransformerRegistry registry;
    private ObfuscationContext context;

    @BeforeEach
    public void setUp() {
        registry = new TransformerRegistry();
        registry.initialize();
        context = new ObfuscationContext(ObfuscationConfig.createDefault());
    }

    @Test
    public void testTransformerRegistryInitialization() {
        assertNotNull(registry.getAllTransformers());
        assertFalse(registry.getAllTransformers().isEmpty());
    }

    @Test
    public void testClassNameObfuscator() {
        ClassNameObfuscator obfuscator = new ClassNameObfuscator();
        assertNotNull(obfuscator);
        assertEquals("class_name_obfuscation", obfuscator.getName());
        assertEquals(100, obfuscator.getPriority());
    }

    @Test
    public void testMethodNameObfuscator() {
        MethodNameObfuscator obfuscator = new MethodNameObfuscator();
        assertNotNull(obfuscator);
        assertEquals("method_name_obfuscation", obfuscator.getName());
        assertEquals(101, obfuscator.getPriority());
    }

    @Test
    public void testFieldNameObfuscator() {
        FieldNameObfuscator obfuscator = new FieldNameObfuscator();
        assertNotNull(obfuscator);
        assertEquals("field_name_obfuscation", obfuscator.getName());
        assertEquals(102, obfuscator.getPriority());
    }

    @Test
    public void testContextExclusions() {
        ObfuscationConfig config = ObfuscationConfig.createDefault();
        config.getExclusions().getClasses().add("com/test/*");

        ObfuscationContext testContext = new ObfuscationContext(config);
        assertTrue(testContext.isClassExcluded("com/test/MyClass"));
        assertFalse(testContext.isClassExcluded("com/other/MyClass"));
    }

    @Test
    public void testMethodExclusions() {
        ObfuscationConfig config = ObfuscationConfig.createDefault();
        config.getExclusions().getMethods().add("mySecretMethod");

        ObfuscationContext testContext = new ObfuscationContext(config);
        assertTrue(testContext.isMethodExcluded("mySecretMethod"));
        assertFalse(testContext.isMethodExcluded("regularMethod"));
    }
}
