package SemanticError;

public class InvalidComponentSemanticError extends SemanticError{
    public InvalidComponentSemanticError(String message, int line, int column) {
        super(message, line, column, ErrorType.INVALID_COMPONENT_MISMATCH);
    }
}
