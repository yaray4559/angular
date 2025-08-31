package ast.nodes.expressions;

import ast.generator.Generator;

public class DotIdentifier extends Expression {
    private String identifier;

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    @Override
    public String generate() {
        return "." + identifier;
    }

    @Override
    public Generator generationCode() {
        return Generator.of("", "." + identifier);
    }
}