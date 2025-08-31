package ast.nodes;

import ast.generator.Generator;

public abstract class Node {
    private int line;
    private int col;

    public void setLine(int line) { this.line = line; }
    public void setCol(int col) { this.col = col; }
    public int getLine() { return line; }
    public int getCol() { return col; }

    public abstract String generate();

    // New code generation API for producing plain HTML and JS
    public Generator generationCode() {
        return Generator.empty();
    }
}