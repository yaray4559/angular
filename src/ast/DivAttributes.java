package AST;

import java.util.List;

public class DivAttributes extends HtmlAttribute{
    private List<NgDirective> directives;
    private List<AngularEvent> events;
    private StyleAttribute style;

    @Override
    public String generate() {
        return "";
    }
}