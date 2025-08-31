package symbol_table;

public class AlreadyDeclaredError extends SemanticError{
    public AlreadyDeclaredError(String message, int line, int column) {
        super(message, line, column, ErrorType.ALREADY_DECLARED);
    }
}
