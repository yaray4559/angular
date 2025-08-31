package ast.generator;

public class Generator {
    private final String html;
    private final String js;

    public Generator(String html, String js) {
        this.html = html == null ? "" : html;
        this.js = js == null ? "" : js;
    }

    public static Generator empty() { return new Generator("", ""); }
    public static Generator of(String html, String js) { return new Generator(html, js); }

    public String html() { return html; }
    public String js() { return js; }

    public Generator merge(Generator other) {
        if (other == null) return this;
        String mergedHtml = this.html + other.html;
        String mergedJs = this.js + (other.js.isEmpty() ? "" : (this.js.isEmpty() ? "" : "\n")) + other.js;
        return new Generator(mergedHtml, mergedJs);
    }
}

