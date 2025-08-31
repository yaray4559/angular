package ast.nodes.expressions;

import ast.generator.Generator;

public class Literal extends Expression {
    private String value;
    private String type; // "string", "number", "boolean"


    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String generate() {
        if (type.equals("string")) {
            return "\"" + value.toString() + "\"";
        }
        return value.toString();
    }

    @Override
    public Generator generationCode() {
        if (type.equals("string")) {
            return Generator.of("", "\"" + value.toString() + "\"");
        }
        return Generator.of("", value.toString());
    }
}