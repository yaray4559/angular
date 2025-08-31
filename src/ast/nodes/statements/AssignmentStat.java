package ast.nodes.statements;


import ast.generator.Generator;
import ast.nodes.expressions.Expression;

public class AssignmentStat extends Statement {
    private String left;
    private Expression right;

    public String getLeft() { return left; }
    public void setLeft(String left) { this.left = left; }
    public Expression getRight() { return right; }
    public void setRight(Expression right) { this.right = right; }

    @Override
    public String generate() {

        return left + " = " + right.generate() + ";";
    }

    @Override
    public Generator generationCode() {

        String js = (left.contains("this.")?left.trim().substring(5,left.length()):left)+ " = " + (right != null ? right.generationCode().js() : "null") + ";";
        return Generator.of("", js);
    }
    @Override
    public String toString() {
        return "AssignmentStat{" +
                "left='" + left + '\'' +
                ", right=" + right +
                '}';
    }

}