package AST;

public abstract class HtmlContent extends Expression {
    @Override
    public Response generationCode() {
        // Default: use existing generate() as HTML fragment
        return Response.of(generate(), "");
    }
}