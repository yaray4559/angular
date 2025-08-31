package ast.nodes.statements;

import ast.generator.Generator;

public class ExportStatement extends Statement {
  private Declaration declaration;

    public String generate() {
        return "export " + declaration.generate();
    }
    
    @Override
    public Generator generationCode() {
        // For plain JS, just generate the declaration without export
        if (declaration != null) {
            return declaration.generationCode();
        }
        return Generator.empty();
    }
    @Override
    public String toString() {
        return "ExportStatement{" +
                "declaration=" + (declaration != null ? declaration.toString() : "null") +
                '}';
    }

    public Declaration getDeclaration() {
        return declaration;
    }

    public void setDeclaration(Declaration declaration) {
        this.declaration = declaration;
    }
}