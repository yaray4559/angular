package ast.nodes.html;

import java.util.List;

import ast.generator.Generator;
import ast.nodes.attributes.HtmlAttribute;
import ast.nodes.contents.HtmlContent;
import ast.nodes.Directives.NgDirective;

public abstract class HtmlElement extends HtmlContent {
    protected String tagName;
    protected List<HtmlAttribute> attributes;
    protected List<HtmlContent> children;

    public HtmlElement(String tagName) {
        this.tagName = tagName;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public List<HtmlAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<HtmlAttribute> attributes) {
        this.attributes = attributes;
    }

    public List<HtmlContent> getContents() {
        return children;
    }

    public void setContents(List<HtmlContent> contents) {
        this.children = contents;
    }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("<").append(tagName);

        // Generate attributes
        if (attributes != null) {
            for (HtmlAttribute attr : attributes) {
                String attrCode = attr.generate();
                if (!attrCode.isEmpty()) {
                    sb.append(" ").append(attrCode);
                }
            }
        }

        sb.append(">");

        // Generate children
        if (children != null) {
            for (HtmlContent child : children) {
                sb.append(child.generate());
            }
        }


        return sb.toString();
    }

    @Override
    public Generator generationCode() {
        StringBuilder htmlOut = new StringBuilder();
        StringBuilder jsOut = new StringBuilder();
        
        // Start opening tag
        htmlOut.append("<").append(tagName);
        
        // Handle attributes
        if (attributes != null) {
            for (HtmlAttribute attr : attributes) {
                // Check if this is an NgDirective (structural directive)
                if (attr instanceof NgDirective) {
                    // For structural directives, we don't add them as attributes
                    // They're handled separately in the directive code generation
                    continue;
                } else {
                    // Handle regular attributes
                    String gen = attr.generate();
                    if (!gen.isEmpty()) {
                        // Clean up Angular-specific syntax for plain HTML
                        gen = gen.replace("[", "").replace("]", "").replace("(", "").replace(")", "")
                                .replace("click", "onclick").replace("\"\"", "\"").replace("\"\"\"", "\"");
                        htmlOut.append(" ").append(gen);
                    }
                }
            }
        }
        
        // Close opening tag
        if (tagName.equals("img")) {
            htmlOut.append("/>\n");
        } else {
            htmlOut.append(">");
        }
        
        // Handle children
        if (children != null) {
            for (HtmlContent child : children) {
                Generator childCode = child.generationCode();
                htmlOut.append(childCode.html());
                jsOut.append(childCode.js());
            }
        }
        
        // Close tag if not self-closing
        if (!tagName.equals("img")) {
            htmlOut.append("</").append(tagName).append(">\n");
        }
        
        // Handle structural directives separately
        if (attributes != null) {
            for (HtmlAttribute attr : attributes) {
                if (attr instanceof NgDirective) {
                    NgDirective ngDir = (NgDirective) attr;
                    Generator directiveCode = ngDir.generationCode();
                    htmlOut.append(directiveCode.html());
                    jsOut.append(directiveCode.js());
                }
            }
        }
        
        return Generator.of(htmlOut.toString(), jsOut.toString());
    }
}
