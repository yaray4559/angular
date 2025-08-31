package AST;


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
    public Response generationCode() {
        return Response.of("", name.equals("product")?"images[index]":name);
    }




@Override
public String toString() {
    return "Identifier('" + name + "')";
}
}