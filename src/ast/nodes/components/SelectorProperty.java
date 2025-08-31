package ast.nodes.components;

import ast.nodes.expressions.StringLiteral;
import ast.nodes.Node;

public class SelectorProperty extends ComponentProperty {
    private final StringLiteral value;

    public SelectorProperty(String name, StringLiteral value) {
        super(name, value);  // Pass both required arguments
        this.value = value;
    }

    // Convenience constructor with fixed "selector" name
    public SelectorProperty(StringLiteral value) {
        this("selector", value);
    }

    public StringLiteral getValue() {
        return value;
    }

    @Override
    public String generate() {
        return getName() + ": " + value.generate();
    }

    @Override
    public String toString() {
        return "SelectorProperty{name=" + getName() + ", value=" + value + "}";
    }
}