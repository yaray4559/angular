package AST;

public class CommaArrayElement extends Expression {
    private ArrayElement element;


    public ArrayElement getElement() { return element; }
    public void setElement(ArrayElement element) { this.element = element; }
    @Override
    public String generate() {
        return ", " + element.generate();
    }

    @Override
    public Response generationCode() {
        if (element != null) {
            Response elemCode = element.generationCode();
            return Response.of("", ", " + (elemCode.js().isEmpty() ? elemCode.html() : elemCode.js()));
        }
        return Response.empty();
    }
}