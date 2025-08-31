package SemanticError;

public class NotDeclarationFunctionSemanticError extends  SemanticError{
    public NotDeclarationFunctionSemanticError(String message, int line, int column) {
        super(message, line, column, ErrorType.UNDECLARED_FUNCTION);
    }
}
