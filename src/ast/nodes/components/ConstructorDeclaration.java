package ast.nodes.components;


import ast.generator.Generator;
import ast.nodes.Node;
import ast.nodes.ParameterList;
import ast.nodes.Utility.Block;

public class ConstructorDeclaration extends Node {
    private ParameterList parameters;
    private Block body;

    public ParameterList getParameters() { return parameters; }
    public void setParameters(ParameterList parameters) { this.parameters = parameters; }
    public Block getBody() { return body; }
    public void setBody(Block body) { this.body = body; }

    @Override
    public String generate() {
        return "constructor(" + parameters.generate() + ") " + body.generate();
    }

    @Override
    public Generator generationCode() {
        StringBuilder js = new StringBuilder("constructor(");
        if (parameters != null) {
            Generator paramCode = parameters.generationCode();
            js.append(paramCode.js());
        }
        js.append(") ");
        if (body != null) {
            Generator bodyCode = body.generationCode();
            js.append(bodyCode.js());
        }
        return Generator.of("", js.toString());
    }
}