
package minilang.cli;

import minilang.exception.EvaluationException;
import minilang.interpreter.ScopeMode;

public record CliOptions(
        Command command,
        String file,
        ScopeMode scopeMode
) {

    public enum Command {
        AST,
        CHECK,
        RUN
    }

    public static final String USAGE =
            "Usage: java -jar minilang.jar <ast|check> FILE "
                    + "or run FILE --scope=static|--scope=dynamic";

    public static CliOptions parse(String[] args) {

        if (args.length < 2 || args[1].isBlank()) {

            throw new EvaluationException(USAGE);
        }

        String file = args[1];

        return switch (args[0]) {

            case "ast", "check" -> {

                if (args.length != 2) {

                    throw new EvaluationException(USAGE);
                }

                Command command = args[0].equals("ast")
                        ? Command.AST
                        : Command.CHECK;

                yield new CliOptions(
                        command,
                        file,
                        ScopeMode.STATIC
                );
            }

            case "run" -> {

                if (args.length != 3) {

                    throw new EvaluationException(USAGE);
                }

                String flag = args[2];

                if (!flag.equals("--scope=static")
                        && !flag.equals("--scope=dynamic")) {

                    throw new EvaluationException(
                            "Invalid scope flag: expected "
                                    + "--scope=static or --scope=dynamic"
                    );
                }

                yield new CliOptions(
                        Command.RUN,
                        file,
                        ScopeMode.fromFlag(flag)
                );
            }

            default -> throw new EvaluationException(
                    USAGE
            );
        };
    }
}
