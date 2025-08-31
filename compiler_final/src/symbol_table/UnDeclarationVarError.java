package symbol_table;

public class UnDeclarationVarError extends  SemanticError{
    public UnDeclarationVarError(String message, int line, int column) {
        super(message, line, column, ErrorType.UNDECLARED_VARIABLE);
    }
}
