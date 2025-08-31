package ast.nodes.attributes;

import ast.generator.Generator;
import ast.nodes.expressions.Expression;

public class AngularEvent extends HtmlAttribute {
    private String eventName;
    private Expression handlerExpression;
    public AngularEvent(){}
    public AngularEvent(String eventName, Expression handlerExpression) {

        this.eventName = eventName;
        this.handlerExpression = handlerExpression;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public void setHandlerExpression(Expression handlerExpression) {
        this.handlerExpression = handlerExpression;
    }

    public String getEventName() {
        return eventName;
    }

    public Expression getHandlerExpression() {
        return handlerExpression;
    }

    @Override
    public String generate() {
        if (handlerExpression == null) {
            return "";
        }
        return "(" + eventName + ")=\"" + handlerExpression.generate() + "\"";
    }

    @Override
    public Generator generationCode() {
        // Convert Angular (click)="handler(args)" to onclick="handler(args)" inline for plain HTML
        if (handlerExpression == null || eventName == null) {
            return Generator.empty();
        }

        String handlerName = handlerExpression.generate().replace("\"", "");
        String htmlAttr = "onclick=\"" + handlerName + "()\"";
        
        // Generate JavaScript function if it doesn't exist
        StringBuilder js = new StringBuilder();
        if ("click".equals(eventName)) {
            js.append("function ").append(handlerName).append("() {\n");
            js.append("  // Handle click event for ").append(handlerName).append("\n");
            js.append("  console.log('Click event triggered for ").append(handlerName).append("');\n");
            js.append("}\n");
        }
        
        return Generator.of(htmlAttr, js.toString());
    }

    // Optional: Convert to HtmlAttribute for easier DOM manipulation

}
