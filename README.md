# ArkOBF - Advanced Java Bytecode Obfuscator

ArkOBF is a powerful, modular Java bytecode obfuscator designed to protect your Java applications from reverse engineering. It uses multiple transformation techniques to make decompiled code significantly harder to understand while preserving the original functionality.

## Features

### Name Obfuscation
- **Class Name Obfuscation**: Rename classes to meaningless identifiers
- **Method Name Obfuscation**: Rename methods while preserving API contracts
- **Field Name Obfuscation**: Rename fields to break code comprehension
- **Package Name Obfuscation**: Restructure package hierarchy

### Control Flow Obfuscation
- **Opaque Predicates**: Insert conditional branches that always evaluate the same way
- **Method Splitting**: Split large methods into smaller fragments
- **Jump Insertion**: Add redundant jumps to complicate control flow
- **Switch Obfuscation**: Transform switch statements into complex if-else chains
- **Loop Obfuscation**: Transform loops into confusing structures

### String Encryption
- **XOR Encryption**: Simple but effective XOR-based string encryption
- **AES Encryption**: Strong encryption for sensitive strings
- **Custom Ciphers**: Support for custom encryption algorithms

### Code Optimization
- **Method Inlining**: Inline small methods for performance
- **Constant Folding**: Evaluate constant expressions
- **Dead Code Removal**: Remove unreachable code before obfuscation
- **Unused Method Removal**: Remove methods that are never called

### Code Transformation
- **Code Splitting**: Fragment methods into smaller pieces
- **Dead Code Insertion**: Add useless operations to confuse analysis
- **Opaque Constants**: Insert opaque constant expressions
- **Number Obfuscation**: Split numeric constants

### Resource Protection
- **Resource Renaming**: Obfuscate resource file names
- **Resource Content Encryption**: Encrypt resource file contents

### Flow Analysis
- **Call Graph Obfuscation**: Reorder methods based on call patterns
- **Flow Flattening**: Flatten control flow structures

### Additional Transformations
- **Local Variable Obfuscation**: Scramble local variable indices
- **Exception Obfuscation**: Insert redundant try-catch blocks
- **Annotation Removal**: Remove debug annotations

## Requirements

- Java 11 or higher
- Maven 3.6+

## Building

```bash
git clone https://github.com/joyelthegamer/ArkOBF.git
cd ArkOBF
mvn clean package
```

This will create a standalone JAR file at `target/ArkOBF-1.0.0.jar`.

## Usage

### Basic Usage

```bash
java -jar ArkOBF-1.0.0.jar -i input.jar -o output.jar
```

### With Configuration File

```bash
java -jar ArkOBF-1.0.0.jar -i input.jar -o output.jar -c config.yml
```

### Command Line Options

```
Usage: ArkOBF [-hV] -i=<input> -o=<output> [-c=<config>] [-d] [-v]
  -c, --config=<config>   Configuration file path
  -d, --dry-run          Perform a dry run without writing output
  -h, --help             Show this help message and exit
  -i, --input=<input>    Input JAR file or directory
  -o, --output=<output>  Output JAR file or directory
  -v, --verbose          Enable verbose output
  -V, --version          Print version information and exit
```

## Configuration

ArkOBF uses YAML configuration files to control which transformers are enabled and their parameters.

### Example Configuration

```yaml
obfuscation:
  enabled_transformers:
    - name_obfuscation
    - string_encryption
    - control_flow_obfuscation
    - method_inlining
  
  name_obfuscation:
    enabled: true
    classes: true
    methods: true
    fields: true
    packages: false
    preserve_serial: true
    preserve_main: true
    preserve_annotations:
      - "Lorg/springframework/*"
      - "Lcom/google/*"
  
  string_encryption:
    enabled: true
    algorithm: "xor"
    key: "default_key"
    min_length: 5
  
  control_flow_obfuscation:
    enabled: true
    opaque_predicates: true
    method_splitting: true
    jump_insertion: true
    switch_obfuscation: false
    loop_obfuscation: true
  
  method_inlining:
    enabled: true
    max_size: 10
    inline_getters_setters: true
  
  exclusions:
    classes:
      - "com/example/keep/*"
    methods:
      - "toString"
      - "equals"
      - "hashCode"
```

### Transformer Configuration

Each transformer can be configured independently:

#### Name Obfuscation
```yaml
name_obfuscation:
  enabled: true
  classes: true
  methods: true
  fields: true
  packages: false
  preserve_serial: true
  preserve_main: true
```

#### String Encryption
```yaml
string_encryption:
  enabled: true
  algorithm: "xor"  # xor, aes
  key: "your_secret_key"
  min_length: 5
```

#### Control Flow Obfuscation
```yaml
control_flow_obfuscation:
  enabled: true
  opaque_predicates: true
  method_splitting: true
  jump_insertion: true
  switch_obfuscation: true
  loop_obfuscation: true
```

## Architecture

ArkOBF is built with a modular architecture:

```
ArkOBF/
├── Main Entry Point (ArkOBF.java)
├── Configuration System
│   ├── ConfigLoader
│   └── ObfuscationConfig
├── Core Processing
│   ├── ClassProcessor
│   ├── TransformerPipeline
│   └── ObfuscationContext
├── Transformers
│   ├── Name Obfuscation
│   ├── Control Flow Obfuscation
│   ├── String Encryption
│   ├── Code Optimization
│   ├── Code Transformation
│   ├── Resource Protection
│   └── Additional Transformers
└── Utilities
    ├── BytecodeUtils
    ├── NameUtils
    └── AnalysisUtils
```

## Transformer Pipeline

Transformers are applied in a specific order to ensure correctness:

1. **Optimizations** (Method inlining, Dead code removal)
2. **Name Obfuscation** (After dependency analysis)
3. **String Encryption** (Before code splitting)
4. **Control Flow Obfuscation** (Last, most disruptive)
5. **Additional Transformations** (As needed)

## Best Practices

1. **Test Thoroughly**: Always test obfuscated code to ensure it works correctly
2. **Preserve APIs**: Use exclusion patterns to preserve public APIs
3. **Keep Originals**: Always keep a backup of your original JAR files
4. **Gradual Application**: Start with minimal obfuscation and increase gradually
5. **Monitor Performance**: Some transformations may impact runtime performance

## Limitations

- Reflection-heavy code may require special handling
- Native methods cannot be obfuscated
- Some annotations must be preserved for frameworks to work
- Dynamic class loading may need exclusions

## Contributing

Contributions are welcome! Please read the contributing guidelines before submitting pull requests.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- ASM team for the excellent bytecode manipulation library
- The open source obfuscation community for techniques and inspiration

## Disclaimer

This tool is intended for legitimate software protection purposes. Use responsibly and in accordance with applicable laws and regulations.
