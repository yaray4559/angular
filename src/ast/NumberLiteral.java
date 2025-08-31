package AST;

public class NumberLiteral extends Literal {
      public NumberLiteral(String value) {
        this.setValue(value);
        this.setType("Number");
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