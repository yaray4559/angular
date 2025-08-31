package ast.nodes.attributes;

import ast.nodes.expressions.AngularExpression;


public class AltAttribute extends HtmlAttribute {
    private   String staticValue;
    private  AngularExpression angularExpression;
    private  boolean isStatic;

    // Constructor for static alt text
  public   AltAttribute(){
        isStatic=false;
    }
    // Constructor for dynamic Angular expression
    public AltAttribute(AngularExpression angularExpression) {

        this.staticValue = null;
        this.angularExpression = angularExpression;
        this.isStatic = false;
    }


    public void setAttribute(AngularExpression angularExpression) {

        this.staticValue = null;
        this.angularExpression = angularExpression;
        this.isStatic = false;
    }
    @Override
    public String generate() {
        if (isStatic) {
            return "alt=\"" + escapeHtml(staticValue) + "\"";
        }
        return "[alt]=\"" + angularExpression.generate() + "\"";
    }



    private String escapeHtml(String input) {
        return input.replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}