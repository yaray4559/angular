package SemanticError;

public class AlreadyDeclaredSemanticError extends SemanticError{
    public AlreadyDeclaredSemanticError(String message, int line, int column) {
        super(message, line, column, ErrorType.ALREADY_DECLARED);
    }
}
