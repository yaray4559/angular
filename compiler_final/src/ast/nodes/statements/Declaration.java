package ast.nodes.statements;

import ast.nodes.Node;

public abstract class Declaration extends Statement {
    private String name;
    private boolean exported;

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isExported() {
        return exported;
    }

    public void setExported(boolean exported) {
        this.exported = exported;
    }

    @Override
    public String generate() {
        return (exported ? "export " : "") + generateDeclaration();
    }
    @Override
    public String toString() {
        return  " Declaration {"+name + '\'' +
                generateDeclaration()+
                '}';
    }
    protected abstract String generateDeclaration();
}