package ast.nodes.expressions;

import ast.generator.Generator;

public class ArrayElement extends Expression {
    private Value value;
    private ObjectExpression object;


    // Getters and setters
    public Value getValue() { return value; }
    public void setValue(Value value) { this.value = value; }
    public ObjectExpression getObject() { return object; }
    public void setObject(ObjectExpression object) { this.object = object; }

    @Override
    public String generate() {
        if (value != null) {
            return value.generate();
        } else   {
            return object.generate();
        }
    }

    @Override
    public Generator generationCode() {
        if (value != null) {
            return value.generationCode();
        } else if (object != null) {
            return object.generationCode();
        }
        return Generator.empty();
    }
}