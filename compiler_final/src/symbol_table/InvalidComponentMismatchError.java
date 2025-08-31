package symbol_table;

public class InvalidComponentMismatchError extends SemanticError{
    public InvalidComponentMismatchError(String message, int line, int column) {
        super(message, line, column, ErrorType.INVALID_COMPONENT_MISMATCH);
    }
}
