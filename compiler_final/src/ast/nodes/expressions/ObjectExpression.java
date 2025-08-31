package ast.nodes.expressions;

import ast.Property;
import ast.generator.Generator;

import java.util.List;

public class ObjectExpression extends Expression {
    private List<Property> properties;
    public ObjectExpression(){}
    public ObjectExpression(List<Property> properties) {
        this.properties = properties;
    }

    public List<Property> getProperties() {
        return properties;
    }


    public void setProperties(List<Property> properties) {
        this.properties = properties;
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < properties.size(); i++) {
            sb.append(properties.get(i).generate());
            if (i < properties.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("}");
        return sb.toString();
    }

    @Override
    public Generator generationCode() {
        if (properties == null || properties.isEmpty()) {
            return Generator.of("", "{}");
        }
        
        StringBuilder js = new StringBuilder("{");
        for (int i = 0; i < properties.size(); i++) {
            if (i > 0) js.append(", ");
            Generator propCode = properties.get(i).generationCode();
            js.append(propCode.js().isEmpty() ? propCode.html() : propCode.js());
        }
        js.append("}");
        return Generator.of("", js.toString());
    }
}