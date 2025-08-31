package AST;

public class DotIdentifier extends Expression {
    private String identifier;

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    @Override
    public String generate() {
        return "." + identifier;
    }

    @Override
    public Response generationCode() {
        return Response.of("", "." + identifier);
    }
}