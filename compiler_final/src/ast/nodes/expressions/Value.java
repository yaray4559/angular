package ast.nodes.expressions;

import ast.generator.Generator;

public class Value extends Expression {
    private Literal literal;
    private Array array;
    private ObjectExpression object;


   public Literal getLiteral() { return literal; }
    public void setLiteral(Literal literal) { this.literal = literal; }
    public Array getArray() { return array; }
    public void setArray(Array array) { this.array = array; }
    public ObjectExpression getObject() { return object; }
    public void setObject(ObjectExpression object) { this.object = object; }

    public String generate() {
        if (literal != null) return literal.generate();
        if (array != null) return array.generate();
        if (object != null) return object.generate();
        return "";
    }

    @Override
    public Generator generationCode() {
        if (literal != null) return literal.generationCode();
        if (array != null) return array.generationCode();
        if (object != null) return object.generationCode();
        return Generator.empty();
    }
}