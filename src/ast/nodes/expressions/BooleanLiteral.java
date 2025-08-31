package ast.nodes.expressions;


import ast.generator.Generator;

public class BooleanLiteral extends Literal {
     public BooleanLiteral(String value) {
        this.setValue(value);
        this.setType("boolean");
    }

    // Getter is inherited from Literal
    // Setter is inherited from Literal

    @Override
    public String generate() {
        return getValue();
    }

    @Override
    public Generator generationCode() {
        return Generator.of(getValue(), "");
    }
} 