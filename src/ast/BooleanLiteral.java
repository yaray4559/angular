package AST;


public class BooleanLiteral extends Literal {
     public BooleanLiteral(String value) {
        this.setValue(value);
        this.setType("boolean");
    }

    // Getter is inherited from Literal
    // Setter is inherited from Literal

    @Override
    public String generate() {
        return getValue();
    }

    @Override
    public Response generationCode() {
        return Response.of(getValue(), "");
    }
} 