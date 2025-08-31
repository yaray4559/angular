package ast.nodes.expressions;

import ast.generator.Generator;

public class StringLiteral extends Literal {
    // Inherits value field from Literal class

    public StringLiteral(String value) {
        this.setValue(value);
        this.setType("string");
    }

    // Getter is inherited from Literal
    // Setter is inherited from Literal

    @Override
    public String generate() {
        return "\"" + getValue() + "\"";
    }

    @Override
    public Generator generationCode() {
        return Generator.of(getValue(), "");
    }
}