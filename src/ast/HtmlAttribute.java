package AST;


public abstract class HtmlAttribute extends HtmlContent {
    public String name;

    public void setName(String name) {
        this.name = name;

    }

    public String getName() {
        return name;
    }

    @Override
    public Response generationCode() {

        // Default to textual attribute representation
        return Response.of(generate(), "");
    }
}