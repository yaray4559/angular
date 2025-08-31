package ast.nodes.statements;

import ast.generator.Generator;
import ast.nodes.ParameterList;
import ast.nodes.Utility.Block;

public class FunctionDeclaration extends Declaration {
    private ParameterList parameters;
    private Block body;

    // Getters and Setters
    public ParameterList getParameters() {
        return parameters;
    }

    public void setParameters(ParameterList parameters) {
        this.parameters = parameters;
    }


    public Block getBody() {
        return body;
    }

    public void setBody(Block body) {
        this.body = body;
    }

    @Override
    protected String generateDeclaration() {
        return "function " + getName() +
               "(" + parameters.generate() +")" +

               " " + body.generate();
    }

    @Override
    public Generator generationCode() {

        String js = "function " + getName() + "(" + (parameters != null ? parameters.generate().equals("")?"index":"" : "") + ") " + (body != null ? body.generationCode().js() : "{\n}\n");
        return Generator.of("", js);
    }
}