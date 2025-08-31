import Grammar.AngularLexer;
import Grammar.AngularParser;
import AST.Response;
import AST.Program;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import SemanticError.SemanticError;
import Visitor.BaseVisitor;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import static org.antlr.v4.runtime.CharStreams.fromFileName;


public class Main {
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";


    private String message;
    public static void main(String[] args) throws IOException {
        String source = "test_code/test.txt";
        CharStream charStream = fromFileName(source);
        AngularLexer lexer = new AngularLexer(charStream);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        AngularParser parser = new AngularParser(tokens);
        ParseTree ast = parser.program();
        BaseVisitor baseVisitor = new BaseVisitor();
        Program program = (Program) baseVisitor.visit(ast);
       // System.out.println(program.generate());
       // baseVisitor.symbolTable.print();


        Response cg = program.generationCode();

        try (PrintWriter html = new PrintWriter(new FileWriter("output/index.html"));
             PrintWriter js = new PrintWriter(new FileWriter("output/script.js"))) {
            html.print(cg.html());
            js.print(cg.js());
        }
        try {
        PrintWriter writer = new PrintWriter(new FileWriter("logger.log"));

        for (SemanticError error:  baseVisitor.getErrors()) {

            System.out.println(RED + error.toString() + RESET);
            writer.append(error.toString()).append("\n");


        }
            writer.close();

        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
