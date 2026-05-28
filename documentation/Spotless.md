# Spotless Plugin

This project uses the [Spotless Plugin](https://github.com/diffplug/spotless). Spotless is a code formatting tool that automatically enforces consistent code style across Java and Kotlin files. It helps maintain clean, readable code and reduces formatting debates in code reviews by automatically applying predefined or custom formatting rules.

## Usage Commands

- Check formatting: `./gradlew spotlessCheck`
- Apply formatting: `./gradlew spotlessApply`

This will print the updates to the console, as well as a text file you can read from if necessary.

## Best Practices

- Run formatting before committing
- Customize rules in `build.gradle`
- Commit the configuration for team consistency