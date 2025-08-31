package ast.nodes.html;

import ast.generator.Generator;
import ast.nodes.attributes.HtmlAttribute;
import ast.nodes.attributes.DivAttributes;
import ast.nodes.contents.HtmlContent;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class GenericElement extends HtmlElement {
    public GenericElement(String tagName) {
        super(tagName);  // Use parent class constructor
    }

    public GenericElement(String tagName, List<HtmlAttribute> attributes, HtmlContent content) {
        this(tagName);
        this.setAttributes(attributes);
        this.setContents(content != null ?
                Collections.singletonList(content) :
                Collections.emptyList());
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

    @Override
    public Generator generationCode() {
        return super.generationCode();
    }
}
