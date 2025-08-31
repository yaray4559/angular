package ast.nodes.expressions;

import ast.generator.Generator;

import java.util.List;

public class AngularExpression extends Expression {
    private String base;
    private List<String> properties;

    public String getBase() { return base; }
    public void setBase(String base) { this.base = base; }
    public List<String> getProperties() { return properties; }
    public void setProperties(List<String> properties) { this.properties = properties; }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder(base);
        for (String prop : properties) {
            sb.append(".").append(prop);
        }
        return sb.toString();
    }

    @Override
    public Generator generationCode() {
        return Generator.of(generate(), "");
    }
}