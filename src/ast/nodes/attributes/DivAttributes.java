package ast.nodes.attributes;

import java.util.List;

import ast.nodes.Directives.NgDirective;

public class DivAttributes extends HtmlAttribute{
    private List<NgDirective> directives;
    private List<AngularEvent> events;
    private StyleAttribute style;

    @Override
    public String generate() {
        return "";
    }
}