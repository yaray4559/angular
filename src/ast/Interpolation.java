package AST;


public class Interpolation extends HtmlAttribute {
    private Expression expression;
 public Expression getExpression() { return expression; }
    public void setExpression(Expression expression) { this.expression = expression; }
    @Override
    public String generate() {
        return "{{" + expression.generate() + "}}";
    }

    @Override
    public Response generationCode() {
        if (expression == null) {
            return Response.empty();
        }

        // Generate HTML with ID for JS to populate
        String exprText = expression.generate().replace("{{", "").replace("}}", "").trim();
        String id = "interpolation-" + exprText.replaceAll("[^a-zA-Z0-9]", "");
        
        StringBuilder html = new StringBuilder();
        html.append("<span id=\"").append(id).append("\"></span>");

        // No JavaScript needed here - the parent functions will handle population
        return Response.of(html.toString(), "");
    }
}
