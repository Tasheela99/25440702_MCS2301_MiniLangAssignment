# MiniLang

MiniLang is a small expression language implemented as a Java 17 command-line application for **MCS2301 — Principles of Programming Languages**.

## Student Information

| Field | Value |
| --- | --- |
| Name | Tasheela Jayawickrama |
| Index number | 25440702 |
| Submission | Individual |
| Repository | [https://github.com/Tasheela99/25440702_MCS2301_MiniLangAssignment.git] |
| Unlisted demonstration video | [YOUTUBE_URL] |

The assignment brief normally defines a two-member group. For this individual implementation, both variant digits have been provisionally set to the final digit of the student's index number. This is a working assumption, not an explicitly stated individual-submission rule in the brief.

## Language Variant

- d1 = 2; d2 = 2.
- Exponentiation (`^`) is right-associative.
- Construct A: built-in `max(a, b)`.
- Construct B: boolean exclusive OR (`xor`), selected from the next construct row because both digits select the same initial row.

The core language supports integer and boolean literals, variables, arithmetic, comparisons (`<` and `==`), boolean operators, let bindings, if expressions, non-recursive functions with one integer parameter and an integer return value, function application, and grouping.

### Operator Precedence

From lowest to highest:

| Operators | Associativity |
| --- | --- |
| or | Left |
| xor | Left |
| and | Left |
| not | Prefix |
| <, == | Non-associative |
| +, - | Left |
| *, / | Left |
| ^ | Right |

## Architecture

```text
Source (.ml) -> Lexer -> Recursive-descent Parser -> AST
                                                   |
                                                   +-> AST Printer
                                                   |
                                                   +-> Type Checker -> Interpreter
```

- `lexer/`: tokens, keywords and source positions.
- `parser/`: hand-written recursive-descent parser; no parser generators.
- `ast/`: immutable expression records and S-expression printer.
- `typechecker/`: static type rules and type inference.
- `environment/`: nested type and runtime environments.
- `interpreter/`: value evaluation, function closures, static and dynamic scoping.
- `cli/`: command validation and UTF-8 source file reading.
- `exception/`: parse, type and evaluation error types.

Integer division rounds toward zero. Division by zero and negative exponents are runtime errors. Static scoping uses a function's captured definition environment; dynamic scoping uses its caller environment. The type checker uses lexical type environments. The implementation uses short-circuit evaluation for `and` and `or`.

## Repository Layout

```text
25440702_MCS2301/
├── src/
│   ├── main/java/minilang/
│   └── test/java/minilang/
├── tests/
│   ├── public/
│   └── mine/
├── pom.xml
├── minilang.jar
├── variant.txt
├── grammar.ebnf
├── parse_tree.txt
├── run_tests.py
├── results.txt
└── README.md
```

## Requirements

- JDK 17 or later.
- Maven.
- Python 3.10 or later for the provided test runner.
- No external runtime dependencies.

## Build

From the repository root:

```powershell
mvn clean package
Copy-Item target/minilang.jar -Destination minilang.jar -Force
```

On Linux/macOS, copy the built JAR with:

```bash
cp target/minilang.jar minilang.jar
```

## Command-Line Interface

```bash
java -jar minilang.jar ast tests/mine/01_variant_power.ml
java -jar minilang.jar check tests/mine/01_variant_power.ml
java -jar minilang.jar run tests/mine/01_variant_power.ml --scope=static
java -jar minilang.jar run tests/mine/01_variant_power.ml --scope=dynamic
```

The first command prints a single S-expression; the second prints `OK` for a well-typed program. The two run commands print the evaluated value only. Errors use the specified prefixes: `PARSE ERROR at line:col: expected token`, `TYPE ERROR:`, and `RUNTIME ERROR:`.

An AST can be displayed even for a syntactically valid program that contains type errors. Type checking does not evaluate expressions; the run command checks types before evaluating.

## Run the Tests

The supplied public test programs and test runner are kept unchanged. The additional test suite covers the working variant, integer-division semantics, two scoping comparisons, and parse, type and runtime errors.

Run the supplied public tests first:

```bash
python run_tests.py tests/public --cmd "java -jar minilang.jar" --out results_public.txt
```

Run the complete test suite and record actual outputs:

```bash
python run_tests.py tests/public tests/mine --cmd "java -jar minilang.jar" --out results.txt
```

On Windows, use `py -3` in place of `python` if required.

The prepared suite contains 17 programs and expects 53 checks (15 public and 38 additional). The actual measured results must be generated from the local final JAR and recorded in `results.txt`; the expected number of checks is not itself evidence of passing tests.

## Exact Test Commands

The commands below correspond to the applicable `# expect` lines in every test program in the prepared suite. They can be run individually from the repository root.

### tests/public/01_arithmetic.ml

```bash
java -jar minilang.jar ast tests/public/01_arithmetic.ml
java -jar minilang.jar check tests/public/01_arithmetic.ml
java -jar minilang.jar run tests/public/01_arithmetic.ml --scope=static
java -jar minilang.jar run tests/public/01_arithmetic.ml --scope=dynamic
```

### tests/public/02_let_if.ml

```bash
java -jar minilang.jar ast tests/public/02_let_if.ml
java -jar minilang.jar check tests/public/02_let_if.ml
java -jar minilang.jar run tests/public/02_let_if.ml --scope=static
java -jar minilang.jar run tests/public/02_let_if.ml --scope=dynamic
```

### tests/public/03_scoping.ml

```bash
java -jar minilang.jar ast tests/public/03_scoping.ml
java -jar minilang.jar check tests/public/03_scoping.ml
java -jar minilang.jar run tests/public/03_scoping.ml --scope=static
java -jar minilang.jar run tests/public/03_scoping.ml --scope=dynamic
```

### tests/public/04_type_error.ml

```bash
java -jar minilang.jar ast tests/public/04_type_error.ml
java -jar minilang.jar check tests/public/04_type_error.ml
```

### tests/public/05_parse_error.ml

```bash
java -jar minilang.jar ast tests/public/05_parse_error.ml
```

### tests/mine/01_variant_power.ml

```bash
java -jar minilang.jar ast tests/mine/01_variant_power.ml
java -jar minilang.jar check tests/mine/01_variant_power.ml
java -jar minilang.jar run tests/mine/01_variant_power.ml --scope=static
java -jar minilang.jar run tests/mine/01_variant_power.ml --scope=dynamic
```

### tests/mine/02_variant_max.ml

```bash
java -jar minilang.jar ast tests/mine/02_variant_max.ml
java -jar minilang.jar check tests/mine/02_variant_max.ml
java -jar minilang.jar run tests/mine/02_variant_max.ml --scope=static
java -jar minilang.jar run tests/mine/02_variant_max.ml --scope=dynamic
```

### tests/mine/03_variant_xor.ml

```bash
java -jar minilang.jar ast tests/mine/03_variant_xor.ml
java -jar minilang.jar check tests/mine/03_variant_xor.ml
java -jar minilang.jar run tests/mine/03_variant_xor.ml --scope=static
java -jar minilang.jar run tests/mine/03_variant_xor.ml --scope=dynamic
```

### tests/mine/04_scope_parameter.ml

```bash
java -jar minilang.jar ast tests/mine/04_scope_parameter.ml
java -jar minilang.jar check tests/mine/04_scope_parameter.ml
java -jar minilang.jar run tests/mine/04_scope_parameter.ml --scope=static
java -jar minilang.jar run tests/mine/04_scope_parameter.ml --scope=dynamic
```

### tests/mine/05_scope_nested.ml

```bash
java -jar minilang.jar ast tests/mine/05_scope_nested.ml
java -jar minilang.jar check tests/mine/05_scope_nested.ml
java -jar minilang.jar run tests/mine/05_scope_nested.ml --scope=static
java -jar minilang.jar run tests/mine/05_scope_nested.ml --scope=dynamic
```

### tests/mine/06_integer_division.ml

```bash
java -jar minilang.jar ast tests/mine/06_integer_division.ml
java -jar minilang.jar check tests/mine/06_integer_division.ml
java -jar minilang.jar run tests/mine/06_integer_division.ml --scope=static
java -jar minilang.jar run tests/mine/06_integer_division.ml --scope=dynamic
```

### tests/mine/07_type_error_arithmetic.ml

```bash
java -jar minilang.jar ast tests/mine/07_type_error_arithmetic.ml
java -jar minilang.jar check tests/mine/07_type_error_arithmetic.ml
```

### tests/mine/08_type_error_argument.ml

```bash
java -jar minilang.jar ast tests/mine/08_type_error_argument.ml
java -jar minilang.jar check tests/mine/08_type_error_argument.ml
```

### tests/mine/09_parse_error_missing_comma.ml

```bash
java -jar minilang.jar ast tests/mine/09_parse_error_missing_comma.ml
```

### tests/mine/10_parse_error_comparison.ml

```bash
java -jar minilang.jar ast tests/mine/10_parse_error_comparison.ml
```

### tests/mine/11_runtime_division.ml

```bash
java -jar minilang.jar ast tests/mine/11_runtime_division.ml
java -jar minilang.jar check tests/mine/11_runtime_division.ml
java -jar minilang.jar run tests/mine/11_runtime_division.ml --scope=static
java -jar minilang.jar run tests/mine/11_runtime_division.ml --scope=dynamic
```

### tests/mine/12_runtime_exponent.ml

```bash
java -jar minilang.jar ast tests/mine/12_runtime_exponent.ml
java -jar minilang.jar check tests/mine/12_runtime_exponent.ml
java -jar minilang.jar run tests/mine/12_runtime_exponent.ml --scope=static
java -jar minilang.jar run tests/mine/12_runtime_exponent.ml --scope=dynamic
```

## Reproducibility and Submission

- The repository contains the source files, prebuilt JAR, variant, grammar, parse trees, test programs, and actual results.
- Keep the repository private until the deadline and follow the brief's required post-deadline visibility period.
- Complete and verify the demonstration video URL before tagging the final submission.
- Keep the report and PowerPoint slides in the LMS submission ZIP, not in the repository.
- The final commit must be tagged `final` before the deadline.
