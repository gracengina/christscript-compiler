# ChristScript Compiler Front End

## Requirements

- JDK 17 or newer
- Windows PowerShell or an equivalent Java/PowerShell environment

## Build

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -d build src\*.java
```

## Run

```powershell
java -cp build Main tests\valid_story.cs
```

The pipeline reports the token stream, AST, globals, local bindings, annotated AST, and three-address IR for valid input. Diagnostics include category, line, column, and description.

## Tests

```powershell
powershell -ExecutionPolicy Bypass -File run_tests.ps1
```

The script compiles the sources and records all test output under `test-results/`. An invalid test passes only when its diagnostics match `tests/expected/` exactly. Tab characters contribute one source column. Eager Boolean evaluation is used consistently. Integer arithmetic uses signed 32-bit values; overflow and constant division by zero are rejected by the semantic analyser.

## Original Improvement: Name Suggestions

When a variable, character or location name does not resolve, the diagnostic suggests the closest valid name of the same kind, e.g. `Undeclared character 'Jesu' in speak statement (did you mean 'Jesus'?)`. See `src/NameSuggester.java` and `tests/err_suggest.cs`. Integer constant folding in the IR generator is a small additional feature.

## Intermediate Representation

Variable bindings use unique names such as `x$1$1`, preventing shadowed variables from colliding in IR. Text literals are emitted with escaped quotes and backslashes. Labels are unique, and repeat counts are evaluated once.
