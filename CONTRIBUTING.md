# Contributing to ArkOBF

Thank you for your interest in contributing to ArkOBF! This document provides guidelines and information for contributors.

## Getting Started

### Prerequisites

- Java 11 or higher
- Maven 3.6+
- Git
- IDE (IntelliJ IDEA, Eclipse, or VS Code recommended)

### Setting Up Development Environment

1. Fork the repository on GitHub
2. Clone your fork locally:
   ```bash
   git clone https://github.com/your-username/ArkOBF.git
   cd ArkOBF
   ```

3. Build the project:
   ```bash
   mvn clean install
   ```

4. Import into your IDE

## Development Workflow

### Branching Strategy

- `main` - Stable release branch
- `develop` - Development branch
- `feature/xxx` - New features
- `bugfix/xxx` - Bug fixes
- `refactor/xxx` - Refactoring

### Making Changes

1. Create a new branch from `develop`:
   ```bash
   git checkout -b feature/my-new-transformer develop
   ```

2. Make your changes

3. Test your changes:
   ```bash
   mvn test
   ```

4. Commit your changes with descriptive messages:
   ```bash
   git commit -m "feat: add new custom transformer"
   ```

5. Push to your fork:
   ```bash
   git push origin feature/my-new-transformer
   ```

6. Create a pull request

## Adding New Transformers

### Transformer Interface

All transformers must implement the `Transformer` interface:

```java
public interface Transformer {
    void transform(ClassNode classNode, ObfuscationContext context);
    String getName();
    int getPriority();
    boolean isEnabled(ObfuscationContext context);
}
```

### Best Practices

1. **Extend AbstractTransformer** for common functionality:

```java
public class MyTransformer extends AbstractTransformer {
    public MyTransformer() {
        super("my_transformer", 150); // Name and priority
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (shouldSkipClass(classNode, context)) {
            return;
        }

        // Your transformation logic here
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        // Check if transformer is enabled in configuration
        return super.isEnabled(context) &&
               context.getConfig().getMyTransformer() != null &&
               context.getConfig().getMyTransformer().isEnabled();
    }
}
```

2. **Use Appropriate Priority**:
   - 0-50: Cleanup and optimization
   - 100-150: Name obfuscation
   - 150-200: String and code transformation
   - 200-250: Control flow obfuscation

3. **Handle Edge Cases**:
   - Skip native methods
   - Preserve constructors
   - Handle reflection
   - Maintain stack frames

4. **Update Configuration**:
   - Add config class in `ObfuscationConfig`
   - Update default configuration
   - Add to schema if applicable

5. **Register Transformer**:
   - Add to `TransformerRegistry.initialize()`
   - Add to documentation

6. **Add Tests**:
   - Write unit tests
   - Add integration tests
   - Test edge cases

7. **Update Documentation**:
   - Add to README
   - Update FEATURES.md
   - Add usage examples

## Code Style

### Java Conventions

- Follow Google Java Style Guide
- Use meaningful variable and method names
- Add Javadoc for public APIs
- Keep methods focused and concise

### Formatting

- Use 4-space indentation
- Maximum line length: 120 characters
- Place braces on the same line
- Use spaces around operators

### Comments

- Javadoc for public classes and methods
- Inline comments for complex logic
- TODO/FIXME comments with issues

## Testing

### Unit Tests

```java
@Test
public void testMyTransformer() {
    MyTransformer transformer = new MyTransformer();
    assertNotNull(transformer);
    assertEquals("my_transformer", transformer.getName());
}
```

### Integration Tests

Test transformers on real bytecode:

```java
@Test
public void testTransformerOnSampleClass() {
    ClassNode classNode = loadClassNode("com/arkobf/test/SampleClass");
    MyTransformer transformer = new MyTransformer();
    ObfuscationContext context = createContext();

    transformer.transform(classNode, context);

    // Verify transformation
}
```

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=TransformerTest

# Run with coverage
mvn test jacoco:report
```

## Documentation

### Code Documentation

- Javadoc for all public APIs
- Parameter descriptions
- Return value descriptions
- Exception documentation

### README Updates

When adding features:
- Update feature list
- Add usage examples
- Update configuration section
- Add new transformer to list

### Examples

Add example configurations for new transformers in `examples/config/`.

## Bug Reports

When reporting bugs:

1. Search existing issues first
2. Use the bug report template
3. Provide:
   - Version information
   - Configuration used
   - Sample input if possible
   - Steps to reproduce
   - Expected vs actual behavior

## Feature Requests

When requesting features:

1. Search existing requests first
2. Use the feature request template
3. Describe the use case
4. Consider implementation complexity
5. Propose API if applicable

## Pull Request Guidelines

### PR Title Format

Use conventional commits:

- `feat:` - New feature
- `fix:` - Bug fix
- `refactor:` - Refactoring
- `docs:` - Documentation
- `test:` - Tests
- `chore:` - Maintenance

Examples:
- `feat: add control flow obfuscation`
- `fix: handle null pointer in name obfuscator`
- `docs: update usage guide`

### PR Description

Include:
- What changes were made
- Why the changes were made
- How to test the changes
- Related issues
- Breaking changes (if any)

### Review Process

1. All PRs must pass CI checks
2. At least one approval required
3. Address review comments
4. Update tests if needed
5. Squash commits if requested

## Project Structure Understanding

### Key Packages

- `com.arkobf.transformer` - All transformers
- `com.arkobf.config` - Configuration system
- `com.arkobf.core` - Core processing
- `com.arkobf.util` - Utility classes
- `com.arkobf.exception` - Exception hierarchy

### Adding New Package

If adding a new transformer category:

1. Create package under `com.arkobf.transformer`
2. Add transformers to the package
3. Update documentation
4. Add examples

## Performance Considerations

### Guidelines

1. **Minimize bytecode overhead** - Don't add unnecessary instructions
2. **Use efficient algorithms** - Consider time complexity
3. **Cache when appropriate** - Avoid repeated computations
4. **Profile changes** - Test performance impact

### Benchmarking

```bash
# Time obfuscation
time java -jar ArkOBF.jar -i input.jar -o output.jar

# Check JAR size
ls -lh output.jar
```

## Security Considerations

### Guidelines

1. **Preserve semantics** - Don't break program behavior
2. **Handle reflection** - Be careful with reflective code
3. **Test thoroughly** - Verify obfuscated code works
4. **Document limitations** - Be clear about what's not obfuscated

## Community

### Code of Conduct

Be respectful, inclusive, and constructive in all interactions.

### Getting Help

- GitHub Issues - Bug reports and feature requests
- Discussions - Questions and ideas
- Documentation - README and guides

## Recognition

Contributors will be:
- Listed in the contributors section
- Credited in release notes
- Recognized for significant contributions

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

## Questions?

Feel free to open a discussion or issue if you have questions about contributing!
