package ast.nodes.expressions;

import ast.generator.Generator;

import java.util.List;

public class ExpressionList extends Expression {

    List<Expression> expressions;
public ExpressionList(){}
    public List<Expression> getExpressions() {
        return expressions;
    }

    public void setExpressions(List<Expression> expressions) {
        this.expressions = expressions;
    }

    public ExpressionList(List<Expression> expressions) {
        this.expressions = expressions;
    }

    @Override
    public String generate() {
        return "";
    }

    @Override
    public Generator generationCode() {
        if (expressions == null || expressions.isEmpty()) {
            return Generator.empty();
        }
        
        StringBuilder js = new StringBuilder();
        for (int i = 0; i < expressions.size(); i++) {
            if (i > 0) js.append(", ");
            Generator exprCode = expressions.get(i).generationCode();
            js.append(exprCode.js().isEmpty() ? exprCode.html() : exprCode.js());
        }
        return Generator.of("", js.toString());
    }
}
