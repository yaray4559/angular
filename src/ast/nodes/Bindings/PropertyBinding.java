package ast.nodes.Bindings;

import ast.generator.Generator;
import ast.nodes.expressions.Expression;

public class PropertyBinding extends Expression {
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
        return "[" + property + "]=\"" + expression.generate() + "\"";
    }

    @Override
    public Generator generationCode() {
        if (property == null || expression == null) {
            return Generator.empty();
        }
        
        String attrValue = expression.generate().replace("\"", "");
        String htmlAttr = property + "=\"" + attrValue + "\"";
        
        // Generate JavaScript to update the attribute dynamically if needed
        StringBuilder js = new StringBuilder();
        if ("src".equals(property) || "alt".equals(property)) {
            js.append("// Property binding for ").append(property).append(": ").append(attrValue).append("\n");
        }
        
        return Generator.of(htmlAttr, js.toString());
    }
}