package ast.nodes.html;

import ast.nodes.attributes.HtmlAttribute;
import ast.nodes.attributes.ImgAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class ImgElement extends HtmlElement {
    public ImgElement() {
        super("img");  // Use parent class constructor
    }

    // Constructor with attributes
    public ImgElement(List<HtmlAttribute> attributes) {
        this();
        this.setAttributes(attributes);
    }

    // Type-safe method to get ImgAttributes specifically
    public List<ImgAttributes> getImgAttributes() {
        List<HtmlAttribute> allAttributes = super.getAttributes();
        if (allAttributes == null) {
            return Collections.emptyList();
        }

        List<ImgAttributes> result = new ArrayList<>();
        for (HtmlAttribute attr : allAttributes) {
            if (attr instanceof ImgAttributes) {
                result.add((ImgAttributes) attr);
            }
        }
        return result;
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder("<img");
        for (HtmlAttribute attr : getAttributes()) {
            sb.append(" ").append(attr.generate());
        }
        sb.append(" />");
        return sb.toString();
    }
}