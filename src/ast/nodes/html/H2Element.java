package ast.nodes.html;

import ast.nodes.Node;
import ast.nodes.attributes.HtmlAttribute;
import ast.nodes.contents.HtmlContent;
import ast.nodes.attributes.DivAttributes;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class H2Element extends HtmlElement {
    public H2Element() {
        super("h2");  // Initialize with the correct tag name
    }

    // Constructor with attributes and content
    public H2Element(List<HtmlAttribute> attributes, HtmlContent content) {
        this();
        this.setAttributes(attributes);
        this.setContents(Collections.singletonList(content));
    }

    // Type-safe method to get DivAttributes specifically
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

    // Don't override getAttributes() - inherit from HtmlElement

    // Convenience method for single content
    public HtmlContent getContent() {
        List<HtmlContent> contents = super.getContents();
        return contents != null && !contents.isEmpty() ? contents.get(0) : null;
    }

    // Convenience method to set single content
    public void setContent(HtmlContent content) {
        super.setContents(content != null ?
                Collections.singletonList(content) :
                Collections.emptyList());
    }
}