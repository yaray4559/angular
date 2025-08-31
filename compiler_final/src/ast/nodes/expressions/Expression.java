package ast.nodes.expressions;

import ast.generator.Generator;
import ast.nodes.Node;

public abstract class Expression extends Node {

    public Generator generationCode() {
        // Default expressions contribute nothing to plain HTML/JS unless overridden
        return Generator.empty();
    }
}