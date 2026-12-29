
package minilang;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import minilang.ast.AstPrinter;
import minilang.ast.Expr;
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

        boolean astCommand = args.length == 2
                && args[0].equals("ast");

        boolean checkCommand = args.length == 2
                && args[0].equals("check");

        boolean runCommand = args.length == 3
                && args[0].equals("run")
                && args[2].equals("--scope=static");

        if (!astCommand && !checkCommand && !runCommand) {

            System.err.println(
                    "Usage: java -jar minilang.jar "
                            + "<ast|check> FILE "
                            + "or run FILE --scope=static"
            );

            return;
        }

        try {
            String source = Files.readString(
                    Path.of(args[1])
            );

            Lexer lexer = new Lexer(source);

            Parser parser = new Parser(
                    lexer.tokenize()
            );

            Expr expression = parser.parse();

            if (astCommand) {

                System.out.println(
                        AstPrinter.print(expression)
                );

                return;
            }

            new TypeChecker().check(expression);

            if (checkCommand) {

                System.out.println("OK");

                return;
            }

            Interpreter interpreter = new Interpreter();

            System.out.println(
                    interpreter.evaluate(expression)
            );

        } catch (ParseException
                 | TypeException
                 | EvaluationException e) {

            System.out.println(e.getMessage());

        } catch (IOException e) {

            System.out.println(
                    "RUNTIME ERROR: cannot read input file"
            );
        }
    }
}
