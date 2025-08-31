package ast.nodes.contents;


import ast.generator.Generator;
import ast.nodes.attributes.HtmlAttribute;
import ast.nodes.expressions.Expression;

public class Interpolation extends HtmlAttribute {
    private Expression expression;
 public Expression getExpression() { return expression; }
    public void setExpression(Expression expression) { this.expression = expression; }
    @Override
    public String generate() {
        return "{{" + expression.generate() + "}}";
    }

    @Override
    public Generator generationCode() {
        if (expression == null) {
            return Generator.empty();
        }

        // Generate HTML with ID for JS to populate
        String exprText = expression.generate().replace("{{", "").replace("}}", "").trim();
        String id = "interpolation-" + exprText.replaceAll("[^a-zA-Z0-9]", "");
        
        StringBuilder html = new StringBuilder();
        html.append("<span id=\"").append(id).append("\"></span>");

        // No JavaScript needed here - the parent functions will handle population
        return Generator.of(html.toString(), "");
    }
}
