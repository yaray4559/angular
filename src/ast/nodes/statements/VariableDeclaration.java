package ast.nodes.statements;


import ast.generator.Generator;
import ast.nodes.expressions.Expression;
import ast.nodes.type.Type;

public class VariableDeclaration extends Declaration {
    private Type type;
    private Expression initializer;

    // Getters and Setters
    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public Expression getInitializer() {
        return initializer;
    }

    public void setInitializer(Expression initializer) {
        this.initializer = initializer;
    }

    @Override
    protected String generateDeclaration() {
        return "let " + getName() +
               (type != null ? ": " + type.generate() : "") +
               (initializer != null ? " = " + initializer.generate() : "") + ";";
    }

    @Override
    public Generator generationCode() {
        String js = "let " + getName() + (initializer != null ? " = " + (initializer.generate().equals("")?"null":initializer.generate()) : "") + ";";
        return Generator.of("", js);
    }
}