package ast.nodes.components;

import ast.generator.Generator;
import ast.nodes.Node;
import ast.nodes.expressions.Expression;

public class ComponentProperty extends Node {
    private  String name;
    private Expression value;
    public ComponentProperty() {

    }
    public ComponentProperty(String name, Expression value) {
        this.name = name;
        this.value = value;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setValue(Expression value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public Object getValue() {
        return value;
    }

    @Override
    public String generate() {
        return name + ": " + value.generate();
    }

    @Override
    public Generator generationCode() {

        if (value == null) return Generator.empty();
        
        // Handle different component property types
        if ("template".equals(name)) {

            // Template generates HTML
            return value.generationCode();
        } else if ("selector".equals(name) || "standalone".equals(name) || "imports".equals(name) || "styles".equals(name)) {
            // These properties don't generate visible HTML/JS
            return Generator.empty();
        } else {
            // Other properties generate JS
            return Generator.of("", value.generate());
        }
    }
}