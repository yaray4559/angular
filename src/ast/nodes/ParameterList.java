// ParameterList.java
package ast.nodes;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ast.generator.Generator;
import ast.nodes.Utility.Parameter;

public class ParameterList extends Node {
    private List<Parameter> parameters;
 public    ParameterList(){
     parameters=new  ArrayList<Parameter>();
 }
public void setParameters(List <Parameter> parameters) {
         this.parameters = parameters;
 }
 public    List<Parameter> getParameters(List <Parameter> parameters) {
   return      this.parameters;
    }
    public String generate() {
        return parameters.stream()
            .map(Parameter::generate)
            .collect(Collectors.joining(", "));
    }

    @Override
    public Generator generationCode() {
        if (parameters == null || parameters.isEmpty()) {
            return Generator.of("", "");
        }
        
        StringBuilder js = new StringBuilder();
        for (int i = 0; i < parameters.size(); i++) {
            if (i > 0) js.append(", ");
            Generator paramCode = parameters.get(i).generationCode();
            js.append(paramCode.js());
        }
        return Generator.of("", js.toString());
    }
}