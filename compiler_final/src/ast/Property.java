package ast;

import ast.generator.Generator;
import ast.nodes.Node;
import ast.nodes.expressions.Expression;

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
    public Generator generationCode() {
        String propName = name;
        if (name.startsWith("\"") && name.endsWith("\"")) {
            propName = name.substring(1, name.length() - 1);
        }
        return Generator.of("", propName + ": " + value.generate());
    }
}