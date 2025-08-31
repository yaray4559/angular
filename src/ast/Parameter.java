package AST;

public class Parameter extends Node {
    private String name;
    private String type;


    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String generate() {
        return name + ": " + type;
    }

    @Override
    public Response generationCode() {
        // For plain JS, just use the parameter name
        return Response.of("", name);
    }
}