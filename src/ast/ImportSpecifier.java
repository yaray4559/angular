package AST;

public class ImportSpecifier extends Node {
    private String importedName;
    private String localName;  // Optional alias

    // Getters and Setters
    public String getImportedName() {
        return importedName;
    }

    public void setImportedName(String importedName) {
        this.importedName = importedName;
    }

    public String getLocalName() {
        return localName;
    }

    public void setLocalName(String localName) {
        this.localName = localName;
    }

    @Override
    public String generate() {
        return localName != null ?
               importedName + " as " + localName :
               importedName;
    }
    @Override
    public String toString() {
        return "ImportSpecifier{" +
                "importedName='" + importedName + '\'' +
                (localName != null ? ", localName='" + localName + '\'' : "") +
                '}';
    }

    @Override
    public Response generationCode() {
        // Skip import specifiers in plain JS generation
        return Response.empty();
    }
}