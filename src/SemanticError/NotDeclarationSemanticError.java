package SemanticError;

public class NotDeclarationSemanticError extends  SemanticError{
    public NotDeclarationSemanticError(String message, int line, int column) {
        super(message, line, column, ErrorType.UNDECLARED_VARIABLE);
    }
}
