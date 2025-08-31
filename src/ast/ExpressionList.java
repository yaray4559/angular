package AST;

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
    public Response generationCode() {
        if (expressions == null || expressions.isEmpty()) {
            return Response.empty();
        }
        
        StringBuilder js = new StringBuilder();
        for (int i = 0; i < expressions.size(); i++) {
            if (i > 0) js.append(", ");
            Response exprCode = expressions.get(i).generationCode();
            js.append(exprCode.js().isEmpty() ? exprCode.html() : exprCode.js());
        }
        return Response.of("", js.toString());
    }
}
