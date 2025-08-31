package ast.nodes.statements;

import java.util.List;
import java.util.stream.Collectors;

import ast.generator.Generator;
import ast.nodes.Node;

public class ImportClause extends Node {
    private boolean importAll;  // For cases like "import * as name"
    private String defaultImport;  // For default imports
    private List<ImportSpecifier> namedImports;  // For named imports

    // Getters and Setters
    public boolean isImportAll() {
        return importAll;
    }

    public void setImportAll(boolean importAll) {
        this.importAll = importAll;
    }

    public String getDefaultImport() {
        return defaultImport;
    }

    public void setDefaultImport(String defaultImport) {
        this.defaultImport = defaultImport;
    }

    public List<ImportSpecifier> getNamedImports() {
        return namedImports;
    }

    public void setNamedImports(List<ImportSpecifier> namedImports) {
        this.namedImports = namedImports;
    }

    @Override
    public String generate() {
        if (importAll) {
            return "* as " + defaultImport;
        }
        if (defaultImport != null && !namedImports.isEmpty()) {
            return defaultImport + ", " + generateNamedImports();
        }
        if (defaultImport != null) {
            return defaultImport;
        }
        return generateNamedImports();
    }

    private String generateNamedImports() {
        return "{" + namedImports.stream()
               .map(ImportSpecifier::generate)
               .collect(Collectors.joining(", ")) + "}";
    }

    @Override
    public Generator generationCode() {
        // Skip import clauses in plain JS generation
        return Generator.empty();
    }
}