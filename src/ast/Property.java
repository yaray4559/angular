package AST;

public class Property extends Node {
    private String name;
    private Expression value;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Expression getValue() { return value; }
    public void setValue(Expression value) { this.value = value; }
    @Override
    public String generate() {


        return name + ": " + value.generate().replace("\"\'","\"").replace("\'\"","\"");
    }

    @Override
    public Response generationCode() {
        String propName = name;
        if (name.startsWith("\"") && name.endsWith("\"")) {
            propName = name.substring(1, name.length() - 1);
        }
        return Response.of("", propName + ": " + value.generate());
    }
}