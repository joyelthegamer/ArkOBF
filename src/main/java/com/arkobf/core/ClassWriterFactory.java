package com.arkobf.core;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;

public class ClassWriterFactory {
    public static ClassWriter create(ClassReader reader) {
        return create(reader, ClassWriter.COMPUTE_MAXS);
    }

    public static ClassWriter create(ClassReader reader, int flags) {
        return new ClassWriter(reader, flags);
    }

    public static ClassWriter create() {
        return new ClassWriter(ClassWriter.COMPUTE_MAXS);
    }
}
