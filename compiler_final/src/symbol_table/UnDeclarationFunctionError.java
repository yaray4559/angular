package symbol_table;

public class UnDeclarationFunctionError extends  SemanticError{
    public UnDeclarationFunctionError(String message, int line, int column) {
        super(message, line, column, ErrorType.UNDECLARED_FUNCTION);
    }
}
