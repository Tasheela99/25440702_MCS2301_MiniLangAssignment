
package minilang.cli;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import minilang.Main;

public final class CliSmokeTest {

    public static void main(String[] args) throws IOException {

        Path file = Files.createTempFile(
                "minilang-test-",
                ".ml"
        );

        String path = file.toString();

        try {

            Files.writeString(file, "10 + true");

            assertOutput(
                    "(+ 10 true)",
                    "ast", path
            );

            assertOutput(
                    "TYPE ERROR: Operator +: expected int but found bool",
                    "check", path
            );

            assertOutput(
                    "TYPE ERROR: Operator +: expected int but found bool",
                    "run", path, "--scope=static"
            );

            Files.writeString(file, "10 / 0");

            assertOutput(
                    "OK",
                    "check", path
            );

            assertOutput(
                    "RUNTIME ERROR: Division by zero",
                    "run", path, "--scope=static"
            );

            Files.writeString(file, "max(1, 2");

            assertOutput(
                    "PARSE ERROR at 1:9: expected )",
                    "ast", path
            );

            Files.writeString(
                    file,
                    """
                    let x = 10 in
                    let fun f(n) = n + x in
                    let x = 20 in
                    f(5)
                    """
            );

            assertOutput(
                    "15",
                    "run", path, "--scope=static"
            );

            assertOutput(
                    "25",
                    "run", path, "--scope=dynamic"
            );

            Files.writeString(file, "2 ^ (0 - 1)");

            assertOutput(
                    "RUNTIME ERROR: Negative exponent",
                    "run", path, "--scope=static"
            );

            Files.writeString(file, "\uFEFF2 + 3");

            assertOutput(
                    "(+ 2 3)",
                    "ast", path
            );

            assertOutput(
                    "RUNTIME ERROR: Invalid scope flag: expected "
                            + "--scope=static or --scope=dynamic",
                    "run", path, "--scope=wrong"
            );

            assertOutput(
                    "RUNTIME ERROR: " + CliOptions.USAGE,
                    "ast", path, "extra"
            );

            assertOutput(
                    "RUNTIME ERROR: " + CliOptions.USAGE
            );

            Files.delete(file);

            assertOutput(
                    "RUNTIME ERROR: cannot read input file",
                    "ast", path
            );

            System.out.println(
                    "CLI smoke tests passed: 14/14"
            );

        } finally {

            Files.deleteIfExists(file);
        }
    }

    private static void assertOutput(
            String expected,
            String... args
    ) {

        String actual = Main.execute(args);

        if (!expected.equals(actual)) {

            throw new AssertionError(
                    "Expected: " + expected
                            + "\nActual: " + actual
            );
        }

        System.out.println("PASS: " + actual);
    }
}
