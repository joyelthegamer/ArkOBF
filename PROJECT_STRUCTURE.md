# ArkOBF - Project Structure

## Overview
ArkOBF is a comprehensive Java bytecode obfuscator with a modular, plugin-based architecture. The project is organized into clear packages with separation of concerns.

## Directory Structure

```
ArkOBF/
├── pom.xml                                    # Maven build configuration
├── README.md                                  # Project documentation
├── LICENSE                                    # MIT License
├── .gitignore                                 # Git ignore rules
│
├── src/
│   ├── main/
│   │   ├── java/com/arkobf/
│   │   │   ├── ArkOBF.java                   # Main entry point with CLI
│   │   │   │
│   │   │   ├── config/                        # Configuration management
│   │   │   │   ├── ObfuscationConfig.java   # Configuration model
│   │   │   │   ├── ConfigLoader.java         # YAML config loader
│   │   │   │   └── TransformerConfig.java    # Individual transformer config
│   │   │   │
│   │   │   ├── core/                          # Core processing infrastructure
│   │   │   │   ├── ClassProcessor.java       # Main class processing logic
│   │   │   │   ├── ClassReaderFactory.java   # ASM ClassReader factory
│   │   │   │   ├── ClassWriterFactory.java   # ASM ClassWriter factory
│   │   │   │   ├── ObfuscationContext.java   # Shared context for transformers
│   │   │   │   └── TransformerPipeline.java  # Orchestrates transformer execution
│   │   │   │
│   │   │   ├── transformer/                   # Transformer system
│   │   │   │   ├── Transformer.java          # Transformer interface
│   │   │   │   ├── AbstractTransformer.java   # Base transformer class
│   │   │   │   └── TransformerRegistry.java   # Transformer registration
│   │   │   │
│   │   │   ├── transformer/name/              # Name obfuscation transformers
│   │   │   │   ├── NameObfuscator.java       # Base name obfuscator
│   │   │   │   ├── AbstractNameObfuscator.java
│   │   │   │   ├── ClassNameObfuscator.java   # Class name obfuscation
│   │   │   │   ├── MethodNameObfuscator.java # Method name obfuscation
│   │   │   │   ├── FieldNameObfuscator.java  # Field name obfuscation
│   │   │   │   └── NameGenerator.java         # Random name generation
│   │   │   │
│   │   │   ├── transformer/controlflow/       # Control flow obfuscation
│   │   │   │   ├── ControlFlowObfuscator.java
│   │   │   │   ├── OpaquePredicateInserter.java
│   │   │   │   ├── MethodSplitter.java
│   │   │   │   ├── JumpInserter.java
│   │   │   │   ├── SwitchObfuscator.java
│   │   │   │   └── LoopObfuscator.java
│   │   │   │
│   │   │   ├── transformer/string/           # String encryption transformers
│   │   │   │   ├── StringEncryptor.java      # Base string encryption
│   │   │   │   ├── XorStringEncryption.java   # XOR-based encryption
│   │   │   │   ├── AesStringEncryption.java   # AES-based encryption
│   │   │   │   └── StringDecryptorClass.java # Helper class generation
│   │   │   │
│   │   │   ├── transformer/optimizer/         # Optimization transformers
│   │   │   │   ├── MethodInliner.java         # Method inlining
│   │   │   │   ├── ConstantFolder.java       # Constant folding
│   │   │   │   ├── DeadCodeRemover.java      # Dead code removal
│   │   │   │   └── UnusedMethodRemover.java  # Unused method removal
│   │   │   │
│   │   │   ├── transformer/code/              # Code transformation transformers
│   │   │   │   ├── CodeSplitter.java         # Method code splitting
│   │   │   │   ├── DeadCodeInserter.java     # Dead code insertion
│   │   │   │   ├── OpaqueConstantInserter.java
│   │   │   │   └── NumberObfuscator.java      # Number obfuscation
│   │   │   │
│   │   │   ├── transformer/resource/         # Resource protection
│   │   │   │   ├── ResourceObfuscator.java
│   │   │   │   └── ResourceRenamer.java
│   │   │   │
│   │   │   ├── transformer/flow/              # Flow analysis transformers
│   │   │   │   ├── FlowFlattener.java
│   │   │   │   └── CallGraphObfuscator.java
│   │   │   │
│   │   │   ├── transformer/other/             # Additional transformers
│   │   │   │   ├── LocalVariableObfuscator.java
│   │   │   │   ├── ExceptionObfuscator.java
│   │   │   │   └── AnnotationRemover.java
│   │   │   │
│   │   │   ├── util/                          # Utility classes
│   │   │   │   ├── BytecodeUtils.java        # Bytecode helpers
│   │   │   │   ├── NameUtils.java           # Name validation
│   │   │   │   ├── RandomUtils.java         # Random utilities
│   │   │   │   ├── LoggingUtils.java        # Logging helpers
│   │   │   │   └── AnalysisUtils.java       # Code analysis
│   │   │   │
│   │   │   └── exception/                     # Exception hierarchy
│   │   │       ├── ObfuscationException.java
│   │   │       ├── TransformerException.java
│   │   │       └── AnalysisException.java
│   │   │
│   │   └── resources/
│   │       ├── config.yml                    # Default configuration
│   │       └── log4j2.xml                    # Logging configuration
│   │
│   └── test/
│       └── java/com/arkobf/test/
│           ├── TransformerTest.java          # Unit tests
│           └── SampleClass.java               # Test sample class
│
└── examples/
    ├── input/
    │   └── Sample.java                       # Example input
    └── config/
        └── example-config.yml               # Example configuration
```

## Key Components

### 1. Main Entry Point
- **ArkOBF.java**: CLI application using Picocli for command-line parsing

### 2. Configuration System
- **ObfuscationConfig**: POJO representing YAML configuration with nested config classes
- **ConfigLoader**: Loads and parses YAML configuration using SnakeYAML

### 3. Core Processing
- **ClassProcessor**: Processes JAR files, directories, and individual class files
- **TransformerPipeline**: Manages transformer execution order and dependencies
- **ObfuscationContext**: Shared context containing configuration, mappings, and statistics

### 4. Transformer System
All transformers implement the `Transformer` interface and extend `AbstractTransformer`:

#### Name Obfuscation (Priority: 100-102)
- Renames classes, methods, fields to meaningless identifiers
- Preserves main methods, constructors, and key Object methods

#### String Encryption (Priority: 150-152)
- XOR and AES encryption for string literals
- Generates decryption helper classes

#### Control Flow Obfuscation (Priority: 200-204)
- Inserts opaque predicates (always-true/false conditions)
- Splits large methods into smaller fragments
- Adds redundant jumps
- Transforms switches to if-else chains
- Obfuscates loops

#### Code Optimization (Priority: 40-55)
- Runs first to clean up code
- Constant folding, dead code removal
- Method inlining

#### Code Transformation (Priority: 180-183)
- Inserts dead code to confuse analysis
- Obfuscates numeric constants
- Splits code blocks

#### Other Transformers (Priority: 30-220)
- Local variable obfuscation
- Exception obfuscation
- Annotation removal
- Flow flattening

### 5. Utilities
- **BytecodeUtils**: Helper methods for bytecode analysis
- **NameUtils**: Name validation and conversion
- **RandomUtils**: Random number generation
- **AnalysisUtils**: Reflection detection and dependency analysis

### 6. Exceptions
- **ObfuscationException**: Base exception class
- **TransformerException**: Transformer-specific errors
- **AnalysisException**: Code analysis failures

## Transformer Pipeline Order

1. **Cleanup** (Priority 30-55)
   - Annotation removal
   - Constant folding
   - Dead code removal

2. **Optimization** (Priority 50-55)
   - Method inlining
   - Unused method removal

3. **Name Obfuscation** (Priority 100-102)
   - Class names
   - Method names
   - Field names

4. **String Encryption** (Priority 150-152)
   - XOR/AES encryption

5. **Code Transformation** (Priority 180-183)
   - Code splitting
   - Dead code insertion
   - Number obfuscation

6. **Control Flow** (Priority 200-204)
   - Opaque predicates
   - Jump insertion
   - Switch obfuscation
   - Loop obfuscation

7. **Flow Analysis** (Priority 220-221)
   - Flow flattening
   - Call graph obfuscation

## Configuration

All transformers are configurable via YAML:

```yaml
obfuscation:
  enabled_transformers: [...]     # List of enabled transformers
  name_obfuscation: {...}        # Name obfuscation settings
  string_encryption: {...}       # String encryption settings
  control_flow_obfuscation: {...} # Control flow settings
  exclusions: {...}              # Classes/methods to exclude
```

## Statistics Tracking

The `ObfuscationContext.Statistics` class tracks:
- Classes processed
- Methods obfuscated
- Fields obfuscated
- Strings encrypted
- Control flows modified

## Dependencies

- **ASM (9.6)**: Bytecode manipulation
- **SLF4J + Logback**: Logging
- **Picocli (4.7.5)**: CLI parsing
- **SnakeYAML (2.2)**: YAML configuration
- **JUnit 5**: Testing

## Building and Running

```bash
mvn clean package
java -jar target/ArkOBF-1.0.0.jar -i input.jar -o output.jar -c config.yml
```

## Design Principles

1. **Modularity**: Each transformer is independent and pluggable
2. **Configurability**: All transformers can be enabled/disabled and configured
3. **Extensibility**: Easy to add new transformers
4. **Safety**: Preserves program semantics through careful analysis
5. **Performance**: Minimizes bytecode bloat while maximizing obfuscation

## Testing

The project includes:
- Unit tests for transformer components
- Sample classes for testing
- Integration test framework
