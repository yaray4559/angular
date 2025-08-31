package ast.nodes.statements;

import java.util.List;

import ast.generator.Generator;
import ast.nodes.Node;

public class InterfaceDeclaration extends Node {
    private String name;
    private List<InterfaceBody> members;

    // Getters and setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<InterfaceBody> getMembers() {
        return members;
    }

    public void setMembers(List<InterfaceBody> members) {
        this.members = members;
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("export interface ").append(name).append(" {\n");
        for (InterfaceBody member : members) {
            sb.append(member.generate()).append("\n");
        }
        sb.append("}");
        return sb.toString();
    }

    @Override
    public Generator generationCode() {
        // Skip interface declarations in plain JS generation
        return Generator.empty();
    }
}