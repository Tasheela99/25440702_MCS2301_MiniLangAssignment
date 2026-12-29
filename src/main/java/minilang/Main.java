
package minilang;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import minilang.ast.AstPrinter;
import minilang.ast.Expr;
import minilang.exception.ParseException;
import minilang.exception.TypeException;
import minilang.lexer.Lexer;
import minilang.parser.Parser;
import minilang.typechecker.TypeChecker;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {

        if (args.length != 2
                || !(args[0].equals("ast")
                || args[0].equals("check"))) {

            System.err.println(
                    "Usage: java -jar minilang.jar <ast|check> FILE"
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

            if (args[0].equals("ast")) {

                System.out.println(
                        AstPrinter.print(expression)
                );

            } else {

                new TypeChecker().check(expression);

                System.out.println("OK");
            }

        } catch (ParseException | TypeException e) {

            System.out.println(e.getMessage());

        } catch (IOException e) {

            System.out.println(
                    "RUNTIME ERROR: cannot read input file"
            );
        }
    }
}
