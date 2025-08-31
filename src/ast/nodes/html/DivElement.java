package ast.nodes.html;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import ast.nodes.attributes.DivAttributes;
import ast.nodes.attributes.HtmlAttribute;

public class DivElement extends HtmlElement {
    public DivElement() {
        super("div");
    }

    // Safe way to get DivAttributes
    public List<DivAttributes> getDivAttributes() {
        List<HtmlAttribute> allAttributes = super.getAttributes();
        if (allAttributes == null) {
            return Collections.emptyList();
        }

        List<DivAttributes> result = new ArrayList<>();
        for (HtmlAttribute attr : allAttributes) {
            if (attr instanceof DivAttributes) {
                result.add((DivAttributes) attr);
            }
        }
        return result;
    }

    // Safe way to set DivAttributes
    public void setDivAttributes(List<DivAttributes> attributes) {
        super.setAttributes(new ArrayList<HtmlAttribute>(attributes));
    }
}