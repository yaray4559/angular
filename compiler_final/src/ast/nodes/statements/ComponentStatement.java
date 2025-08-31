package ast.nodes.statements;

import ast.generator.Generator;
import ast.nodes.Utility.Block;

public class ComponentStatement extends Statement {
    private Decorator decorator;
    private Block body;

    // Constructor
    public ComponentStatement() {

    }
    public ComponentStatement(Decorator decorator, Block body) {
        this.decorator = decorator;
        this.body = body;
    }

    // Getter for decorator
    public Decorator getDecorator() {
        return decorator;
    }

    // Setter for decorator
    public void setDecorator(Decorator decorator) {
        this.decorator = decorator;
    }

    // Getter for body
    public Block getBody() {
        return body;
    }

    // Setter for body
    public void setBody(Block body) {
        this.body = body;
    }

    // Generate method implementation
    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();

        // Generate decorator code
        if (decorator != null) {
            sb.append(decorator.generate());
        }

        // Generate component body
        if (body != null) {
            sb.append(body.generate());
        }

        return sb.toString();
    }

    @Override
    public Generator generationCode() {

        Generator cg = Generator.empty();
        if (decorator != null) {
            cg = cg.merge(decorator.generationCode());
        }
        if (body != null) {
            cg = cg.merge(body.generationCode());
        }
        return cg;
    }

    // Optional: toString() method for debugging
    @Override
    public String toString() {
        return "ComponentStatement{" +
                "decorator=" + decorator +
                ", body=" + body +
                '}';
    }
}