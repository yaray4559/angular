package ast.nodes.expressions;


import ast.generator.Generator;

/**
 * Represents an identifier in the AST (variable names, function names, template references, etc.)
 */
public class Identifier extends Expression {
    private final String name;

    public Identifier(String name) {

        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    @Override
    public String generate() {

        return name;
    }

    @Override
    public Generator generationCode() {
        return Generator.of("", name.equals("product")?"images[index]":name);
    }




@Override
public String toString() {
    return "Identifier('" + name + "')";
}
}