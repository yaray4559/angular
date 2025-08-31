package ast.nodes.attributes;

public class StyleAttribute extends HtmlAttribute {
    private String value;
public StyleAttribute(){
    super.setName("Style");
}

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    @Override
    public String generate() {
        return "style=\"" + value + "\"";
    }
}