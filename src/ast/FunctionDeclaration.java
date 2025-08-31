package AST;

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
    public Response generationCode() {

        String js = "function " + getName() + "(" + (parameters != null ? parameters.generate().equals("")?"index":"" : "") + ") " + (body != null ? body.generationCode().js() : "{\n}\n");
        return Response.of("", js);
    }
}