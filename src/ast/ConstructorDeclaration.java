package AST;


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
    public Response generationCode() {
        StringBuilder js = new StringBuilder("constructor(");
        if (parameters != null) {
            Response paramCode = parameters.generationCode();
            js.append(paramCode.js());
        }
        js.append(") ");
        if (body != null) {
            Response bodyCode = body.generationCode();
            js.append(bodyCode.js());
        }
        return Response.of("", js.toString());
    }
}