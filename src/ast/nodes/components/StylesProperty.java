package ast.nodes.components;

import java.util.List;

import ast.nodes.expressions.Expression;

public class StylesProperty extends ComponentProperty {
    private final Expression value;

    // Constructor that matches parent class requirements
    public StylesProperty(String name, Expression value) {
        super(name, value);
        this.value = value;
    }

    // Convenience constructor with fixed "styles" name
    public StylesProperty(Expression value) {
        this("styles", value);
    }


    public Expression getValue() {
        return value;
    }

    @Override
    public String generate() {
        if (value == null ) {
            return "styles: []";
        }
        return "styles: ['" + value + "']";
    }

    @Override
    public String toString() {
        return "StylesProperty{name=" + getName() + ", value='" + value.toString() + "'}";
    }
}