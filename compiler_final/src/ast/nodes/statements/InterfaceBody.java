package ast.nodes.statements;

import ast.generator.Generator;
import ast.nodes.Node;
import ast.nodes.type.Type;

public class InterfaceBody extends Node {
    private String name;
    private Type type;
    public InterfaceBody() {}
    // Constructor
    public InterfaceBody(String name, Type type) {
        this.name = name;
        this.type = type;
    }

    // Getters
    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setType(Type type) {
        this.type = type;
    }

    // Generates the TypeScript interface member declaration
    public String generate() {
        return name + ": " + type.generate() + ";";
    }

    // toString for debugging
    @Override
    public String toString() {
        return "InterfaceBody{" +
                "name='" + name + '\'' +
                ", type=" + type +
                '}';
    }

    @Override
    public Generator generationCode() {
        // Skip interface body in plain JS generation
        return Generator.empty();
    }
}