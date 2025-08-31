// ParameterList.java
package AST;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
    public Response generationCode() {
        if (parameters == null || parameters.isEmpty()) {
            return Response.of("", "");
        }
        
        StringBuilder js = new StringBuilder();
        for (int i = 0; i < parameters.size(); i++) {
            if (i > 0) js.append(", ");
            Response paramCode = parameters.get(i).generationCode();
            js.append(paramCode.js());
        }
        return Response.of("", js.toString());
    }
}