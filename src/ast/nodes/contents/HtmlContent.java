package ast.nodes.contents;

import ast.generator.Generator;
import ast.nodes.expressions.Expression;

public abstract class HtmlContent extends Expression {
    @Override
    public Generator generationCode() {
        // Default: use existing generate() as HTML fragment
        return Generator.of(generate(), "");
    }
}