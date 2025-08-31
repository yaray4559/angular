package ast.nodes.expressions;

import ast.generator.Generator;

public class CommaArrayElement extends Expression {
    private ArrayElement element;


    public ArrayElement getElement() { return element; }
    public void setElement(ArrayElement element) { this.element = element; }
    @Override
    public String generate() {
        return ", " + element.generate();
    }

    @Override
    public Generator generationCode() {
        if (element != null) {
            Generator elemCode = element.generationCode();
            return Generator.of("", ", " + (elemCode.js().isEmpty() ? elemCode.html() : elemCode.js()));
        }
        return Generator.empty();
    }
}