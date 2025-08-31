package AST;

import java.util.List;

public class Template extends Expression {
    private List<HtmlContent> contents;

    // Getters and setters

    public List<HtmlContent> getContents() {
        return contents;
    }

    public void setContents(List<HtmlContent> contents) {
        this.contents = contents;
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("template: `");
        for (HtmlContent content : contents) {
            sb.append(content.generate());
        }
        sb.append("`");
        return sb.toString();
    }

    @Override
    public Response generationCode() {

        StringBuilder html = new StringBuilder();
        StringBuilder js = new StringBuilder();
        if (contents != null) {
            for (HtmlContent content : contents) {
                Response part = content.generationCode();

                html.append(part.html());
                if (!part.js().isEmpty()) js.append(part.js()).append("\n");
            }
        }
        return Response.of(html.toString(), js.toString());
    }
}
