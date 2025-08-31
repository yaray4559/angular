package symbol_table;

public class ParametersError extends SemanticError{
    public ParametersError(String message, int line, int column) {
        super(message, line, column, ErrorType.PARAMETER_TYPE_MISMATCH);
    }
}
