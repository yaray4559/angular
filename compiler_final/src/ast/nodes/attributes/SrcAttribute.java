package ast.nodes.attributes;

import ast.nodes.expressions.AngularExpression;

public class SrcAttribute extends ImgAttributes {
    private AngularExpression expression;
    public  SrcAttribute(){
        super.setName("Src");
    }
    public AngularExpression getExpression() { return expression; }
    public void setExpression(AngularExpression expression) { this.expression = expression; }

    @Override
    public String generate() {
        return "src=\"" + expression.generate() + "\"";
    }
}