package AST;

public class Response {
    private final String html;
    private final String js;

    public Response(String html, String js) {
        this.html = html == null ? "" : html;
        this.js = js == null ? "" : js;
    }

    public static Response empty() { return new Response("", ""); }
    public static Response of(String html, String js) { return new Response(html, js); }

    public String html() { return html; }
    public String js() { return js; }

    public Response merge(Response other) {
        if (other == null) return this;
        String mergedHtml = this.html + other.html;
        String mergedJs = this.js + (other.js.isEmpty() ? "" : (this.js.isEmpty() ? "" : "\n")) + other.js;
        return new Response(mergedHtml, mergedJs);
    }
}

