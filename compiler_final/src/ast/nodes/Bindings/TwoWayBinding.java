package ast.nodes.Bindings;

import ast.generator.Generator;
import ast.nodes.expressions.Expression;

public class TwoWayBinding extends Expression {
    private String property;
    private Expression expression;

    // Getters and setters

    public String getProperty() {
        return property;
    }

    public void setProperty(String property) {
        this.property = property;
    }

    public Expression getExpression() {
        return expression;
    }

    public void setExpression(Expression expression) {
        this.expression = expression;
    }

    @Override
    public String generate() {
        return "[(" + property + ")]=\"" + expression.generate() + "\"";
    }

    @Override
    public Generator generationCode() {
        // Simplified: output as plain attribute
        String attr = property + "=\"" + expression.generate().replace("\"", "&quot;") + "\"";
        return Generator.of(attr, "");
    }
}