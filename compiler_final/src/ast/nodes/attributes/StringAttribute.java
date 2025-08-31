package ast.nodes.attributes;

public class StringAttribute extends HtmlAttribute{
    private String value;


    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    @Override
    public String generate() {
        return value;
    }
}
