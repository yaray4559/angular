package AST;

public class AngularBinding extends HtmlAttribute {
    String name;
    private Expression expression;

    public String getName() { return name; }
     public void setProperty(String name) { this.name = name; }
     public Expression getExpression() { return expression; }
     public void setExpression(Expression expression) { this.expression = expression; }


    @Override
    public String generate() {
        return "[" + name + "]=\"" + expression.generate() + "\"";
    }

    @Override
    public Response generationCode() {
        if (name == null || expression == null) return Response.empty();
        String attr = name + "=\"" + expression.generate().replace("\"", "&quot;") + "\"";
        return Response.of(attr, "");
    }
}