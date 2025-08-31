package ast.nodes.expressions;

import ast.generator.Generator;

import java.util.List;
import java.util.stream.Collectors;

public class Array extends Expression {
    private List<ArrayElement> elements;
  public List<ArrayElement> getElements() { return elements; }
    public void setElements(List<ArrayElement> elements) { this.elements = elements; }
    public String generate() {
        return "[" + elements.stream()
               .map(ArrayElement::generate)
               .collect(Collectors.joining(", ")) + "]";
    }

    @Override
    public Generator generationCode() {
        if (elements == null || elements.isEmpty()) {
            return Generator.of("", "[]");
        }
        
        StringBuilder js = new StringBuilder("[");
        for (int i = 0; i < elements.size(); i++) {
            if (i > 0) js.append(", ");
            Generator elemCode = elements.get(i).generationCode();
            js.append(elemCode.js().isEmpty() ? elemCode.html() : elemCode.js());
        }
        js.append("]");
        return Generator.of("", js.toString());
    }
}