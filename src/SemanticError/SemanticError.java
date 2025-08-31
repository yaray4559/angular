package SemanticError;

public class SemanticError {

    private String message;
    private int line;
    private int column;
    private ErrorType type;

    public enum ErrorType {
        UNDECLARED_VARIABLE,
        UNDECLARED_FUNCTION,
        INVALID_COMPONENT_MISMATCH,
        PARAMETER_TYPE_MISMATCH,
        ALREADY_DECLARED

        }

    public SemanticError(String message, int line, int column, ErrorType type) {
        this.message = message;
        this.line = line;
        this.column = column;
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public ErrorType getType() {
        return type;
    }

    @Override
    public String toString() {
        return String.format("Error at line %d, column %d: %s", line, column, message);
    }
} 