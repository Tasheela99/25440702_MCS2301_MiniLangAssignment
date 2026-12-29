
package minilang.cli;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import minilang.exception.EvaluationException;

public final class SourceReader {

    private SourceReader() {
    }

    public static String read(String file) {

        try {
            String source = Files.readString(
                    Path.of(file),
                    StandardCharsets.UTF_8
            );

            if (source.startsWith("\uFEFF")) {
                return source.substring(1);
            }

            return source;

        } catch (
                IOException
                | InvalidPathException
                | SecurityException e
        ) {

            throw new EvaluationException(
                    "cannot read input file"
            );
        }
    }
}
