# ArkOBF - Features Overview

## Core Features

### 1. **Modular Architecture**
- Plugin-based transformer system
- Easy to add custom transformers
- Configurable transformer pipeline
- Priority-based execution order

### 2. **Command-Line Interface**
- Simple and intuitive CLI using Picocli
- Support for JAR files, directories, and individual class files
- Configuration file support
- Dry-run mode for testing
- Verbose logging option
- Statistics reporting

### 3. **Configuration Management**
- YAML-based configuration
- Default configuration included
- Per-transformer settings
- Exclusion patterns for classes and methods
- Preserved annotations support

## Transformer Categories

### Name Obfuscation

#### Class Name Obfuscator
- Renames classes to meaningless identifiers
- Preserves main classes (configurable)
- Preserves Serializable classes
- Supports exclusion patterns
- Automatic name generation

#### Method Name Obfuscator
- Renames methods to short identifiers
- Preserves constructors
- Preserves main method
- Preserves Object methods (toString, equals, hashCode)
- Preserves native methods
- Configurable exclusions

#### Field Name Obfuscator
- Renames fields to short identifiers
- Skips constants (final static)
- Skips serialVersionUID
- Configurable exclusions

#### Name Generator
- Generates random short names (a, b, c, aa, ab, etc.)
- Maintains uniqueness within scope
- Configurable patterns

### Control Flow Obfuscation

#### Opaque Predicate Inserter
- Inserts always-true/false conditional branches
- Disguises predicates with arithmetic
- Breaks static analysis
- Configurable insertion rate

#### Method Splitter
- Splits large methods into smaller fragments
- Creates helper methods for code fragments
- Preserves method semantics
- Configurable method size threshold

#### Jump Inserter
- Adds redundant jump instructions
- Creates confusing control flow
- Breaks linear analysis
- Configurable insertion rate

#### Switch Obfuscator
- Converts switch statements to if-else chains
- Makes control flow harder to follow
- Maintains switch semantics
- Optional transformation

#### Loop Obfuscator
- Obfuscates loop structures
- Inserts redundant operations in loops
- Breaks pattern matching
- Optional transformation

### String Encryption

#### String Encryptor (Base)
- Abstract base for string encryption
- Configurable minimum string length
- Supports multiple algorithms

#### XOR String Encryption
- Fast and efficient XOR encryption
- Inline decryption logic
- No additional class dependencies
- Configurable encryption key

#### AES String Encryption
- Strong encryption for sensitive strings
- Generates decryption helper class
- Configurable encryption key
- More secure but adds overhead

#### String Decryptor Class Generator
- Generates helper classes for decryption
- Supports multiple algorithms
- Optimized decryption routines

### Code Optimization

#### Method Inliner
- Inlines small methods
- Reduces method call overhead
- Configurable size threshold
- Optional getter/setter inlining

#### Constant Folder
- Evaluates constant expressions
- Reduces bytecode size
- Improves runtime performance
- Runs before obfuscation

#### Dead Code Remover
- Removes unreachable code
- Removes redundant NOPs
- Cleans up redundant jumps
- Runs before obfuscation

#### Unused Method Remover
- Removes private methods never called
- Analyzes method calls across class
- Preserves public API
- Configurable behavior

### Code Transformation

#### Code Splitter
- Splits methods with goto jumps
- Breaks linear code flow
- Makes analysis harder
- Configurable split rate

#### Dead Code Inserter
- Inserts useless operations
- Adds complexity without changing semantics
- Multiple patterns of dead code
- Configurable insertion rate

#### Opaque Constant Inserter
- Inserts opaque constant expressions
- Hides actual constant values
- Breaks constant propagation
- Configurable insertion rate

#### Number Obfuscator
- Splits numeric constants into expressions
- Example: 42 → (27 + 15)
- Makes constant analysis difficult
- Configurable threshold

### Resource Protection

#### Resource Obfuscator
- Base class for resource transformations
- Configurable enabling

#### Resource Renamer
- Renames resource files to random names
- Updates resource references in bytecode
- Maintains file extensions
- Configurable renaming

### Flow Analysis

#### Flow Flattener
- Flattens control flow structures
- Breaks nested structures
- Makes pattern matching difficult
- Configurable transformation

#### Call Graph Obfuscator
- Reorders methods based on call patterns
- Obfuscates call relationships
- Placeholder for future implementation

### Other Transformers

#### Local Variable Obfuscator
- Renames local variables
- Skips 'this' and parameters
- Simple index-based naming
- Improves readability resistance

#### Exception Obfuscator
- Inserts redundant try-catch blocks
- Breaks exception flow analysis
- Maintains exception semantics
- Configurable insertion rate

#### Annotation Remover
- Removes debug annotations
- Preserves framework annotations (Spring, etc.)
- Reduces metadata leakage
- Configurable preservation patterns

## Utility Features

### Bytecode Utils
- Method analysis helpers
- Access flag checking
- Signature parsing
- Instruction classification

### Name Utils
- Java identifier validation
- Name conversion utilities
- Descriptor generation
- Type analysis

### Random Utils
- Random number generation
- String generation
- Array operations
- Seeded random for reproducibility

### Analysis Utils
- Reflection detection
- Class reference analysis
- Method call analysis
- Dependency tracking

### Logging Utils
- Structured logging helpers
- Statistics reporting
- Error handling
- Debug utilities

## Configuration Features

### Flexible Exclusion System
- Class-level exclusions with wildcards
- Method-level exclusions
- Annotation-based preservation
- Framework annotation patterns

### Statistics Tracking
- Classes processed count
- Methods obfuscated count
- Fields obfuscated count
- Strings encrypted count
- Control flows modified count

### Context Management
- Shared transformation context
- Name mapping storage
- Configuration access
- Statistics aggregation

## Safety Features

### Semantic Preservation
- Careful bytecode transformation
- Stack frame management
- Exception handling preservation
- Maintain program behavior

### Reflection Awareness
- Reflection detection
- Special handling for reflection
- Exclusion for reflective classes
- Analysis warnings

### Framework Compatibility
- Preserves framework annotations
- Excludes common framework patterns
- Maintains serialization compatibility
- Preserves public API (configurable)

## Performance Considerations

### Minimal Overhead
- Efficient ASM usage
- Smart transformer selection
- Configurable transformation levels
- Cache for repeated operations

### Bytecode Size Control
- Configurable transformation intensity
- Balance between obfuscation and size
- Optional compression support
- Dead code removal

### Runtime Performance
- Minimal impact from simple transformations
- Trade-off for complex obfuscations
- Configurable optimization level
- Performance profiling support

## Extensibility

### Custom Transformers
- Simple abstract base class
- Clear interface contract
- Easy registration system
- Priority-based ordering

### Plugin Architecture
- Transformer registry pattern
- Dynamic transformer loading (future)
- Configuration-driven enabling
- Dependency management

## Testing Support

### Unit Tests
- Transformer testing framework
- Sample test classes
- Configuration validation
- Statistics verification

### Integration Tests
- End-to-end obfuscation testing
- JAR processing tests
- Multi-class obfuscation
- Verification of obfuscated code

## Documentation

### Comprehensive README
- Feature overview
- Installation instructions
- Usage examples
- Best practices

### Usage Guide
- Detailed configuration options
- Transformer descriptions
- Common use cases
- Troubleshooting guide

### Project Structure
- Architecture documentation
- Package organization
- Component descriptions
- Design principles

## Security Features

### String Protection
- Multiple encryption algorithms
- Configurable key management
- Inline decryption
- Helper class generation

### Control Flow Protection
- Multiple obfuscation techniques
- Predicate insertion
- Jump obfuscation
- Flow flattening

### Metadata Reduction
- Annotation removal
- Debug info stripping
- Name obfuscation
- Constant hiding

## Developer Experience

### Clear Logging
- Progress indicators
- Statistics reporting
- Error messages
- Debug output (verbose mode)

### Dry Run Mode
- Preview transformations
- Validate configuration
- Test without modifying files
- Safe experimentation

### Verbose Mode
- Detailed transformation logs
- Per-class statistics
- Transformer execution tracking
- Debug information

## Summary

ArkOBF provides a comprehensive, modular, and extensible bytecode obfuscation solution with:

- **20+ transformers** across multiple categories
- **Flexible configuration** via YAML
- **Safety features** to preserve program semantics
- **Extensibility** for custom transformers
- **Professional documentation** and examples
- **CLI interface** for easy integration
- **Statistics tracking** for analysis
- **Framework compatibility** for real-world use

The project is designed for both novice users (with sensible defaults) and advanced users (with granular control over every transformation).
