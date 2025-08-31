package ast.nodes.statements;

import ast.generator.Generator;
import ast.nodes.components.ComponentProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.*;

public class Decorator extends Statement {
    private  String decoratorType;
    private  Map<String, ComponentProperty> properties = new HashMap<>();;
    public Decorator() {

    }
    public Decorator(String decoratorType) {
        this.decoratorType = decoratorType;
        this.properties = new LinkedHashMap<>();
    }
public void setDecoratorType(String name){
  this.decoratorType=name;
}
    public void addProperty(ComponentProperty property) {
        this.properties.put(property.getName(), property);
    }

    public ComponentProperty getProperty(String name) {
        return properties.get(name);
    }

    public List<ComponentProperty> getProperties() {
        return new ArrayList<>(properties.values());
    }

    public String getDecoratorType() {
        return decoratorType;
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("@").append(decoratorType).append("({\n");

        boolean first = true;
        for (ComponentProperty prop : properties.values()) {
            if (!first) {
                sb.append(",\n");
            }
            sb.append("  ").append(prop.generate());
            first = false;
        }

        sb.append("\n})");
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Decorator{" +
                "type='" + decoratorType + '\'' +
                ", properties=" + properties + '}';
    }

    @Override
    public Generator generationCode() {
        Generator cg = Generator.empty();

        // Extract component properties for HTML generation
        if (properties != null) {
            for (ComponentProperty prop : properties.values()) {
                cg = cg.merge(prop.generationCode());
            }
        }
        
        return cg;
    }
}