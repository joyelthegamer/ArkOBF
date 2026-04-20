package com.arkobf.core;

import org.objectweb.asm.ClassReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClassReaderFactory {
    public static ClassReader create(Path classFile) throws IOException {
        byte[] bytes = Files.readAllBytes(classFile);
        return new ClassReader(bytes);
    }

    public static ClassReader create(byte[] classBytes) {
        return new ClassReader(classBytes);
    }
}
