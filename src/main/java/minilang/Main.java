
package minilang;

import minilang.ast.AstPrinter;
import minilang.ast.Expr;
import minilang.cli.CliOptions;
import minilang.cli.SourceReader;
import minilang.exception.EvaluationException;
import minilang.exception.ParseException;
import minilang.exception.TypeException;
import minilang.interpreter.Interpreter;
import minilang.lexer.Lexer;
import minilang.parser.Parser;
import minilang.typechecker.TypeChecker;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {

        System.out.println(execute(args));
    }

    public static String execute(String[] args) {

        try {
            CliOptions options = CliOptions.parse(args);

            String source = SourceReader.read(
                    options.file()
            );

            Lexer lexer = new Lexer(source);

            Parser parser = new Parser(
                    lexer.tokenize()
            );

            Expr expression = parser.parse();

            return switch (options.command()) {

                case AST -> AstPrinter.print(expression);

                case CHECK -> {

                    new TypeChecker().check(expression);

                    yield "OK";
                }

                case RUN -> {

                    new TypeChecker().check(expression);

                    Interpreter interpreter =
                            new Interpreter(
                                    options.scopeMode()
                            );

                    yield interpreter
                            .evaluate(expression)
                            .toString();
                }
            };

        } catch (
                ParseException
                | TypeException
                | EvaluationException e
        ) {

            return e.getMessage();
        }
    }
}
