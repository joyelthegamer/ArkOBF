# ArkOBF - Usage Guide

## Installation

### Building from Source

```bash
git clone https://github.com/joyelthegamer/ArkOBF.git
cd ArkOBF
mvn clean package
```

This will create `target/ArkOBF-1.0.0.jar` which can be run standalone.

## Basic Usage

### Obfuscate a JAR File

```bash
java -jar ArkOBF-1.0.0.jar -i input.jar -o output.jar
```

### Obfuscate with Custom Configuration

```bash
java -jar ArkOBF-1.0.0.jar -i input.jar -o output.jar -c my-config.yml
```

### Dry Run (No Changes Made)

```bash
java -jar ArkOBF-1.0.0.jar -i input.jar -o output.jar --dry-run
```

### Verbose Mode

```bash
java -jar ArkOBF-1.0.0.jar -i input.jar -o output.jar --verbose
```

## Command Line Options

```
Usage: ArkOBF [-hVv] -i=<input> -o=<output> [-c=<config>] [-d]

  -c, --config=<config>   Configuration file path
  -d, --dry-run          Perform a dry run without writing output
  -h, --help             Show this help message and exit
  -i, --input=<input>    Input JAR file or directory
  -o, --output=<output>  Output JAR file or directory
  -v, --verbose          Enable verbose output
  -V, --version          Print version information and exit
```

## Configuration

ArkOBF uses YAML configuration files for fine-grained control over obfuscation settings.

### Minimal Configuration

```yaml
obfuscation:
  enabled_transformers:
    - class_name_obfuscation
    - method_name_obfuscation
    - field_name_obfuscation
```

### Complete Configuration Example

```yaml
obfuscation:
  # List of transformers to enable (order doesn't matter)
  enabled_transformers:
    - annotation_remover
    - constant_folder
    - dead_code_removal
    - class_name_obfuscation
    - method_name_obfuscation
    - field_name_obfuscation
    - string_encryption
    - local_variable_obfuscation
    - opaque_predicate_inserter
    - jump_inserter
    - dead_code_insertion

  # Name obfuscation settings
  name_obfuscation:
    enabled: true              # Enable name obfuscation
    classes: true              # Rename classes
    methods: true              # Rename methods
    fields: true               # Rename fields
    packages: false            # Rename packages
    preserve_serial: true      # Keep Serializable class names
    preserve_main: true        # Keep main class name
    preserve_annotations:       # Preserve annotated classes
      - "Lorg/springframework/*"
      - "Lcom/google/*"

  # String encryption settings
  string_encryption:
    enabled: true              # Enable string encryption
    algorithm: "xor"           # xor or aes
    key: "your_secret_key"     # Encryption key
    min_length: 5              # Minimum string length to encrypt

  # Control flow obfuscation settings
  control_flow_obfuscation:
    enabled: true              # Enable control flow obfuscation
    opaque_predicates: true     # Insert always-true/false conditions
    method_splitting: false    # Split large methods
    jump_insertion: true       # Add redundant jumps
    switch_obfuscation: false  # Convert switches to if-else
    loop_obfuscation: false    # Obfuscate loops

  # Method inlining settings
  method_inlining:
    enabled: false             # Enable method inlining
    max_size: 10              # Max method size to inline
    inline_getters_setters: true

  # Code transformation settings
  code_transformation:
    enabled: true
    code_splitting: false      # Split code blocks
    dead_code_insertion: true  # Insert useless operations
    opaque_constants: false    # Insert opaque constant expressions
    number_obfuscation: false  # Obfuscate numeric constants

  # Resource obfuscation settings
  resource_obfuscation:
    enabled: false
    rename_files: false        # Rename resource files
    encrypt_content: false     # Encrypt resource contents

  # Flow analysis settings
  flow_analysis:
    enabled: false
    flow_flattening: false     # Flatten control flow
    call_graph_obfuscation: false

  # Exclusions
  exclusions:
    classes:                   # Classes to skip
      - "com/example/api/*"
      - "com/example/public/*"
    methods:                   # Methods to keep
      - "main"
      - "toString"
      - "equals"
      - "hashCode"
```

## Available Transformers

### Name Obfuscation
- `class_name_obfuscation` - Rename classes
- `method_name_obfuscation` - Rename methods
- `field_name_obfuscation` - Rename fields

### String Encryption
- `string_encryption` - Encrypt string literals
- `xor_string_encryption` - XOR-based encryption
- `aes_string_encryption` - AES-based encryption

### Control Flow Obfuscation
- `opaque_predicate_inserter` - Insert always-true/false conditions
- `method_splitter` - Split methods into smaller pieces
- `jump_inserter` - Add redundant jumps
- `switch_obfuscator` - Convert switches to if-else chains
- `loop_obfuscator` - Obfuscate loops

### Optimization
- `method_inlining` - Inline small methods
- `constant_folder` - Evaluate constant expressions
- `dead_code_removal` - Remove unreachable code
- `unused_method_removal` - Remove unused methods

### Code Transformation
- `code_splitter` - Split code blocks
- `dead_code_inserter` - Insert useless code
- `opaque_constant_inserter` - Insert opaque constants
- `number_obfuscator` - Obfuscate numeric constants

### Resource Protection
- `resource_obfuscation` - General resource obfuscation
- `resource_renamer` - Rename resource files

### Flow Analysis
- `flow_flattener` - Flatten control flow
- `call_graph_obfuscator` - Obfuscate call patterns

### Other Transformers
- `local_variable_obfuscation` - Obfuscate local variable names
- `exception_obfuscator` - Insert redundant try-catch blocks
- `annotation_remover` - Remove debug annotations

## Best Practices

### 1. Start Simple

Begin with basic name obfuscation:

```yaml
obfuscation:
  enabled_transformers:
    - class_name_obfuscation
    - method_name_obfuscation
    - field_name_obfuscation
```

### 2. Test After Each Step

Always test the obfuscated JAR to ensure it works correctly:

```bash
java -jar obfuscated.jar
```

### 3. Preserve Public APIs

Use exclusions to keep your public API intact:

```yaml
obfuscation:
  exclusions:
    classes:
      - "com/yourcompany/api/*"
```

### 4. Handle Reflection Carefully

Reflection-heavy code may need exclusions:

```yaml
obfuscation:
  name_obfuscation:
    preserve_serial: true  # Keep Serializable classes
```

### 5. Keep Originals

Always maintain backups of your original JAR files:

```bash
cp original.jar original.jar.backup
java -jar ArkOBF.jar -i original.jar -o obfuscated.jar
```

### 6. Gradual Obfuscation

Increase obfuscation level gradually:

1. Name obfuscation only
2. Add string encryption
3. Add control flow obfuscation
4. Add other transformations

### 7. Monitor Performance

Some transformations (like method splitting) can impact runtime performance. Test your application's performance after obfuscation.

## Common Use Cases

### Protecting a Desktop Application

```yaml
obfuscation:
  enabled_transformers:
    - class_name_obfuscation
    - method_name_obfuscation
    - field_name_obfuscation
    - string_encryption
    - opaque_predicate_inserter
    - jump_inserter

  string_encryption:
    algorithm: "xor"
    key: "your_app_secret_key"
```

### Protecting a Library

```yaml
obfuscation:
  enabled_transformers:
    - field_name_obfuscation
    - string_encryption
    - dead_code_insertion

  exclusions:
    classes:
      - "com/yourlib/api/*"
    methods:
      - "toString"
      - "equals"
      - "hashCode"
```

### Maximum Protection

```yaml
obfuscation:
  enabled_transformers:
    - annotation_remover
    - constant_folder
    - dead_code_removal
    - class_name_obfuscation
    - method_name_obfuscation
    - field_name_obfuscation
    - string_encryption
    - local_variable_obfuscation
    - opaque_predicate_inserter
    - jump_inserter
    - dead_code_insertion
    - number_obfuscation
    - flow_flattener

  string_encryption:
    algorithm: "xor"
    key: "long_random_key_here"
    min_length: 3
```

## Troubleshooting

### Issue: Obfuscated JAR Won't Run

**Solution**: Disable aggressive transformers:

```yaml
obfuscation:
  enabled_transformers:
    - class_name_obfuscation
    - method_name_obfuscation
```

### Issue: Reflection Failures

**Solution**: Exclude classes using reflection:

```yaml
obfuscation:
  exclusions:
    classes:
      - "com/example/reflect/*"
```

### Issue: Framework Annotations Not Working

**Solution**: Preserve framework annotations:

```yaml
obfuscation:
  name_obfuscation:
    preserve_annotations:
      - "Lorg/springframework/*"
      - "Ljavax/*"
```

### Issue: Verification Errors

**Solution**: Disable method splitting and complex transformations:

```yaml
obfuscation:
  control_flow_obfuscation:
    method_splitting: false
    switch_obfuscation: false
```

## Tips

1. **Always test** the obfuscated application before distribution
2. **Use version control** to track original and obfuscated versions
3. **Document your configuration** for reproducible builds
4. **Consider performance** - some obfuscations add runtime overhead
5. **Keep backups** - you may need to revert to original code
6. **Start with less aggressive settings** and increase gradually
7. **Monitor statistics** in verbose mode to understand what's being transformed
8. **Use dry-run mode** to preview changes without writing files

## Statistics

When running in verbose mode, ArkOBF provides statistics:

```
=== Obfuscation Statistics ===
Classes processed: 150
Methods obfuscated: 850
Fields obfuscated: 1200
Strings encrypted: 95
Control flows modified: 450
============================
```

## Advanced Topics

### Custom Transformers

You can extend the `AbstractTransformer` class to create custom transformers:

```java
public class MyCustomTransformer extends AbstractTransformer {
    public MyCustomTransformer() {
        super("my_custom_transformer", 250);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        // Your transformation logic here
    }
}
```

Register it in `TransformerRegistry`:

```java
register(new MyCustomTransformer());
```

### Integration with Build Tools

#### Maven

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-antrun-plugin</artifactId>
    <executions>
        <execution>
            <phase>package</phase>
            <configuration>
                <target>
                    <java jar="path/to/ArkOBF.jar" fork="true">
                        <arg value="-i"/>
                        <arg value="${project.build.directory}/${project.build.finalName}.jar"/>
                        <arg value="-o"/>
                        <arg value="${project.build.directory}/${project.build.finalName}-obf.jar"/>
                        <arg value="-c"/>
                        <arg value="config.yml"/>
                    </java>
                </target>
            </configuration>
            <goals>
                <goal>run</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

#### Gradle

```groovy
task obfuscate(type: JavaExec) {
    classpath = files('path/to/ArkOBF.jar')
    main = 'com.arkobf.ArkOBF'
    args = [
        '-i', "${buildDir}/libs/${project.name}-${version}.jar",
        '-o', "${buildDir}/libs/${project.name}-${version}-obf.jar",
        '-c', 'config.yml'
    ]
}

build.finalizedBy(obfuscate)
```

## Support

For issues, questions, or contributions, please visit the GitHub repository.
