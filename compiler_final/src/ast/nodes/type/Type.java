package ast.nodes.type;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ast.generator.Generator;
import ast.nodes.Node;

public class Type extends Node {
    private String name;
    private List<Type> genericParameters;
   public Type(){
        genericParameters=new ArrayList<Type>();
    }
       public String getName() { return name; }
       public void setName(String name) { this.name = name; }

    public List<Type> getParameters() { return genericParameters; }
    public void setParameters( List<Type> genericParameters ) { this.genericParameters = genericParameters; }
    @Override
    public String generate() {
        if (genericParameters.isEmpty()) {
            return name;
        }
        return name + "<" + genericParameters.stream().map(Type::generate).collect(Collectors.joining(", ")) + ">";
    }

    @Override
    public Generator generationCode() {
        // Skip type annotations in plain JS generation
        return Generator.empty();
    }
}