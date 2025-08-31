package SemanticError;

public class ParametersSemanticError extends SemanticError{
    public ParametersSemanticError(String message, int line, int column) {
        super(message, line, column, ErrorType.PARAMETER_TYPE_MISMATCH);
    }
}
