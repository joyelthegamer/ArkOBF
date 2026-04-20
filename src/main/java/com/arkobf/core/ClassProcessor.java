package com.arkobf.core;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;

public class ClassProcessor {
    private static final Logger logger = LoggerFactory.getLogger(ClassProcessor.class);

    private final ObfuscationContext context;
    private final TransformerPipeline pipeline;

    public ClassProcessor(ObfuscationContext context, TransformerPipeline pipeline) {
        this.context = context;
        this.pipeline = pipeline;
    }

    public void process(Path input, Path output) throws Exception {
        if (Files.isDirectory(input)) {
            processDirectory(input, output);
        } else if (input.toString().endsWith(".jar")) {
            processJarFile(input, output);
        } else if (input.toString().endsWith(".class")) {
            processClassFile(input, output);
        } else {
            throw new IllegalArgumentException("Unsupported input type: " + input);
        }
    }

    private void processDirectory(Path input, Path output) throws IOException {
        logger.info("Processing directory: {}", input);

        Files.walkFileTree(input, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                if (file.toString().endsWith(".class")) {
                    Path relativePath = input.relativize(file);
                    Path outputPath = output.resolve(relativePath);
                    Files.createDirectories(outputPath.getParent());
                    
                    try {
                        processClassFile(file, outputPath);
                    } catch (Exception e) {
                        logger.error("Failed to process class file: {}", file, e);
                        throw new IOException("Failed to process class file: " + file, e);
                    }
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private void processJarFile(Path inputJar, Path outputJar) throws Exception {
        logger.info("Processing JAR file: {}", inputJar);

        if (!context.isDryRun()) {
            Files.createDirectories(outputJar.getParent());
        }

        try (JarFile jarFile = new JarFile(inputJar.toFile())) {
            JarOutputStream jos = context.isDryRun() ? null : new JarOutputStream(Files.newOutputStream(outputJar));

            jarFile.stream().forEach(entry -> {
                try {
                    if (entry.getName().endsWith(".class")) {
                        processJarEntry(jarFile, entry, jos);
                    } else {
                        copyJarEntry(jarFile, entry, jos);
                    }
                } catch (Exception e) {
                    logger.error("Failed to process JAR entry: {}", entry.getName(), e);
                    throw new RuntimeException("Failed to process JAR entry: " + entry.getName(), e);
                }
            });

            if (jos != null) {
                jos.close();
            }
        }
    }

    private void processJarEntry(JarFile jarFile, JarEntry entry, JarOutputStream jos) throws Exception {
        String className = entry.getName()
                .replace(".class", "")
                .replace('/', '.');

        if (context.isClassExcluded(className)) {
            logger.debug("Skipping excluded class: {}", className);
            copyJarEntry(jarFile, entry, jos);
            return;
        }

        try (InputStream is = jarFile.getInputStream(entry)) {
            ClassReader reader = new ClassReader(is);
            ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
            
            ClassNode classNode = new ClassNode();
            reader.accept(classNode, 0);
            
            pipeline.transform(classNode);
            
            classNode.accept(writer);
            
            if (jos != null) {
                ZipEntry newEntry = new ZipEntry(entry.getName());
                jos.putNextEntry(newEntry);
                jos.write(writer.toByteArray());
                jos.closeEntry();
            }
        }

        context.getStatistics().incrementClassesProcessed();
        logger.debug("Processed class: {}", className);
    }

    private void copyJarEntry(JarFile jarFile, JarEntry entry, JarOutputStream jos) throws IOException {
        if (jos == null) {
            return;
        }

        try (InputStream is = jarFile.getInputStream(entry)) {
            jos.putNextEntry(new ZipEntry(entry.getName()));
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                jos.write(buffer, 0, bytesRead);
            }
            jos.closeEntry();
        }
    }

    private void processClassFile(Path inputFile, Path outputFile) throws Exception {
        byte[] classBytes = Files.readAllBytes(inputFile);
        ClassReader reader = new ClassReader(classBytes);
        ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
        
        ClassNode classNode = new ClassNode();
        reader.accept(classNode, 0);
        
        String className = classNode.name.replace('/', '.');
        if (context.isClassExcluded(className)) {
            logger.debug("Skipping excluded class: {}", className);
            if (!context.isDryRun()) {
                Files.createDirectories(outputFile.getParent());
                Files.write(outputFile, classBytes);
            }
            return;
        }
        
        pipeline.transform(classNode);
        
        classNode.accept(writer);
        
        if (!context.isDryRun()) {
            Files.createDirectories(outputFile.getParent());
            Files.write(outputFile, writer.toByteArray());
        }
        
        context.getStatistics().incrementClassesProcessed();
        logger.debug("Processed class file: {}", inputFile);
    }
}
