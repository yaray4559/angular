package AST;

public abstract class Expression extends Node {

    public Response generationCode() {
        // Default expressions contribute nothing to plain HTML/JS unless overridden
        return Response.empty();
    }
}