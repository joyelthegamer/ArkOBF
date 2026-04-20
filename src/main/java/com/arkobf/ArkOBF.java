package com.arkobf;

import com.arkobf.config.ConfigLoader;
import com.arkobf.config.ObfuscationConfig;
import com.arkobf.core.ClassProcessor;
import com.arkobf.core.ObfuscationContext;
import com.arkobf.core.TransformerPipeline;
import com.arkobf.exception.ObfuscationException;
import com.arkobf.transformer.TransformerRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Callable;

@Command(name = "ArkOBF", mixinStandardHelpOptions = true, version = "ArkOBF 1.0.0",
        description = "Advanced Java bytecode obfuscator with multiple powerful transformers")
public class ArkOBF implements Callable<Integer> {

    private static final Logger logger = LoggerFactory.getLogger(ArkOBF.class);

    @Option(names = {"-i", "--input"}, description = "Input JAR file or directory", required = true)
    private String inputPath;

    @Option(names = {"-o", "--output"}, description = "Output JAR file or directory", required = true)
    private String outputPath;

    @Option(names = {"-c", "--config"}, description = "Configuration file path")
    private String configPath;

    @Option(names = {"-d", "--dry-run"}, description = "Perform a dry run without writing output")
    private boolean dryRun;

    @Option(names = {"-v", "--verbose"}, description = "Enable verbose output")
    private boolean verbose;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new ArkOBF()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() throws Exception {
        logger.info("Starting ArkOBF obfuscation process");
        logger.info("Input: {}", inputPath);
        logger.info("Output: {}", outputPath);
        
        if (dryRun) {
            logger.info("Dry run mode - no changes will be written");
        }

        // Load configuration
        ObfuscationConfig config = loadConfig();
        
        // Validate paths
        validatePaths();
        
        // Initialize context
        ObfuscationContext context = new ObfuscationContext(config);
        context.setVerbose(verbose);
        context.setDryRun(dryRun);
        
        // Initialize transformer registry
        TransformerRegistry registry = new TransformerRegistry();
        registry.initialize();
        
        // Create and configure pipeline
        TransformerPipeline pipeline = new TransformerPipeline(context, registry);
        pipeline.configure(config);
        
        // Process input
        ClassProcessor processor = new ClassProcessor(context, pipeline);
        Path input = Paths.get(inputPath);
        Path output = Paths.get(outputPath);
        
        try {
            processor.process(input, output);
            logger.info("Obfuscation completed successfully!");
            
            // Print statistics
            if (verbose) {
                printStatistics(context);
            }
            
            return 0;
        } catch (ObfuscationException e) {
            logger.error("Obfuscation failed: {}", e.getMessage(), e);
            return 1;
        }
    }

    private ObfuscationConfig loadConfig() {
        if (configPath != null && !configPath.isEmpty()) {
            logger.info("Loading configuration from: {}", configPath);
            ConfigLoader loader = new ConfigLoader();
            return loader.load(configPath);
        } else {
            logger.info("Using default configuration");
            return ObfuscationConfig.createDefault();
        }
    }

    private void validatePaths() {
        Path input = Paths.get(inputPath);
        if (!Files.exists(input)) {
            throw new IllegalArgumentException("Input path does not exist: " + inputPath);
        }

        Path output = Paths.get(outputPath);
        Path outputParent = output.getParent();
        if (outputParent != null && !Files.exists(outputParent)) {
            throw new IllegalArgumentException("Output parent directory does not exist: " + outputParent);
        }
    }

    private void printStatistics(ObfuscationContext context) {
        logger.info("=== Obfuscation Statistics ===");
        logger.info("Classes processed: {}", context.getStatistics().getClassesProcessed());
        logger.info("Methods obfuscated: {}", context.getStatistics().getMethodsObfuscated());
        logger.info("Fields obfuscated: {}", context.getStatistics().getFieldsObfuscated());
        logger.info("Strings encrypted: {}", context.getStatistics().getStringsEncrypted());
        logger.info("Control flows modified: {}", context.getStatistics().getControlFlowsModified());
        logger.info("============================");
    }
}
