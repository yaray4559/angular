package ast.nodes.attributes;


import ast.generator.Generator;
import ast.nodes.contents.HtmlContent;

public abstract class HtmlAttribute extends HtmlContent {
    public String name;

    public void setName(String name) {
        this.name = name;

    }

    public String getName() {
        return name;
    }

    @Override
    public Generator generationCode() {

        // Default to textual attribute representation
        return Generator.of(generate(), "");
    }
}