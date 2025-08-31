package AST;

public class ImportStatement extends Statement {
    private ImportClause clause;
    private StringLiteral source;

    // Constructors
    public ImportStatement() {}

    public ImportStatement(ImportClause clause, StringLiteral source) {
        this.clause = clause;
        this.source = source;
    }

    // Getters and Setters
    public ImportClause getClause() {
        return clause;
    }

    public void setClause(ImportClause clause) {
        this.clause = clause;
    }

    public StringLiteral getSource() {
        return source;
    }

    public void setSource(StringLiteral source) {
        this.source = source;
    }

    // Generate method with improved formatting
    @Override
    public String generate() {
        if (clause == null || source == null) {
            throw new IllegalStateException("Incomplete import statement - both clause and source must be set");
        }
        return "import " + clause.generate() + " from " + source.generate() + ";";
    }

    // toString for debugging
    @Override
    public String toString() {
        return "ImportStatement{" +
                "clause=" + (clause != null ? clause.toString() : "null") +
                ", source=" + (source != null ? source.toString() : "null") +
                '}';
    }

    @Override
    public Response generationCode() {
        // Skip import statements in plain JS generation
        return Response.empty();
    }
}