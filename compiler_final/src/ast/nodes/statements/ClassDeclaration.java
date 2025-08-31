package ast.nodes.statements;

import ast.generator.Generator;

import java.util.ArrayList;
import java.util.List;


public class ClassDeclaration extends Declaration {
    private List<Statement> members;

    public ClassDeclaration() {
    this.members=new ArrayList<Statement>();
    }
    // Constructor
    public ClassDeclaration(String name, boolean isExported, List<Statement> members) {
        super.setName(name);
        super.setExported(isExported);
        this.members = members;
    }

    // Getters and Setters
    public List<Statement> getMembers() {
        return members;
    }

    public void setMembers(List<Statement> members) {
        this.members = members;
    }

    // Add a single member
    public void addMember(Statement member) {
        this.members.add(member);
    }

    // Remove a member
    public boolean removeMember(Statement member) {
        return this.members.remove(member);
    }

    @Override
    protected String generateDeclaration() {
        StringBuilder sb = new StringBuilder();

        // Add export modifier if needed
        if (isExported()) {
            sb.append("export ");
        }

        // Class declaration
        sb.append("class ").append(getName()).append(" {\n");

        // Class members
        for (Statement member : members) {
            // Indent each member
            sb.append("    ").append(member.generate().replace("\n", "\n    ")).append("\n");
        }

        sb.append("}");
        return sb.toString();
    }

    @Override
    public String toString() {
        return "ClassDeclaration{" +
                "name='" + getName() + '\'' +
                ", isExported=" + isExported() +
                ", members=" + members + '}';
    }

    @Override
    public Generator generationCode() {
        StringBuilder js = new StringBuilder();

        
        if (members != null) {
            for (Statement member : members) {
                Generator memberCode = member.generationCode();
                if (!memberCode.js().isEmpty()) {
                    js.append("    ").append(memberCode.js().replace("\n", "\n    ")).append("\n");
                }
            }
        }
        
        js.append("\n");
        return Generator.of("", js.toString());
    }
}