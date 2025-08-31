// NgDirective.java
package ast.nodes.Directives;

import ast.generator.Generator;
import ast.nodes.attributes.HtmlAttribute;
import ast.nodes.expressions.Expression;

public class NgDirective extends HtmlAttribute {
    private String type;
    private Expression expression;

     public String getType() { return type; }
      public void setType(String type) { this.type = type; }
      public Expression getExpression() { return expression; }
      public void setExpression(Expression expression) { this.expression = expression; }

    public String generate() {
        return "*" + type + "=\"" + expression.generate() + "\"";
    }

    @Override
    public Generator generationCode() {
        if (type == null || expression == null) {
            return Generator.empty();
        }

        if ("ngFor".equals(type)) {
            String loopVar = expression.generate().replace("\"", "");
            String collectionName = loopVar.contains(" of ") ?
                loopVar.split(" of ")[1].trim() : "items";
            String itemVar = loopVar.contains(" of ") ?
                loopVar.split(" of ")[0].replace("let ", "").trim() : "item";

            StringBuilder html = new StringBuilder();
            StringBuilder js = new StringBuilder();

            // Generate clean container for dynamic content
            html.append("<div id=\"").append(collectionName).append("-container\"></div>\n");

            // Generate JavaScript function to populate the container
            js.append("function populate").append(collectionName.substring(0, 1).toUpperCase())
                .append(collectionName.substring(1)).append("() {\n")
                .append("  const container = document.getElementById('").append(collectionName).append("-container');\n")
                .append("  container.innerHTML = '';\n")
                .append("  ").append(collectionName).append(".forEach((").append(itemVar).append(", index) => {\n")
                .append("    const div = document.createElement('div');\n")
                .append("    div.className = 'item';\n")
                .append("    div.onclick = () => selectProduct(index);\n")
                .append("    div.innerHTML = `<p>${").append(itemVar).append(".name}</p><img src=\"${").append(itemVar).append(".source}\" alt=\"${").append(itemVar).append(".name}\" style=\"width: 100px; display: block;\">`;\n")
                .append("    container.appendChild(div);\n")
                .append("  });\n")
                .append("}\n");

            return Generator.of(html.toString(), js.toString());

        } else if ("ngIf".equals(type)) {
            String condition = expression.generate().replace("\"", "").trim();
            String safeCondition = condition.replaceAll("[^a-zA-Z0-9]", "_");

            StringBuilder html = new StringBuilder();
            StringBuilder js = new StringBuilder();
            
            // Generate clean conditional container
            html.append("<div id=\"").append(safeCondition).append("-container\" style=\"display: none;\">\n")
                .append("  <h2><span id=\"interpolation-").append(safeCondition).append("name\"></span></h2>\n")
                .append("  <img id=\"").append(safeCondition).append("-image\" src=\"\" alt=\"\" style=\"width: 200px; display: block; margin-bottom: 10px;\"/>\n")
                .append("  <p><span id=\"interpolation-").append(safeCondition).append("details\"></span></p>\n")
                .append("  <button id=\"").append(safeCondition).append("-open-btn\">Open Product in New Tab</button>\n")
                .append("</div>\n");

            // Generate clean JavaScript function to update the conditional display
            js.append("function update").append(safeCondition.substring(0, 1).toUpperCase())
                .append(safeCondition.substring(1)).append("() {\n")
                .append("  const container = document.getElementById('").append(safeCondition).append("-container');\n")
                .append("  if (").append(condition).append(") {\n")
                .append("    container.style.display = 'block';\n")
                .append("    document.getElementById('interpolation-").append(safeCondition).append("name').textContent = ")
                .append(condition).append(".name;\n")
                .append("    document.getElementById('interpolation-").append(safeCondition).append("details').textContent = ")
                .append(condition).append(".details;\n")
                .append("    document.getElementById('").append(safeCondition).append("-image').src = ")
                .append(condition).append(".source;\n")
                .append("    document.getElementById('").append(safeCondition).append("-image').alt = ")
                .append(condition).append(".name;\n")
                .append("    \n")
                .append("    // Button opens new tab with product info\n")
                .append("    const btn = document.getElementById('").append(safeCondition).append("-open-btn');\n")
                .append("    btn.onclick = () => {\n")
                .append("      const newWin = window.open('', '_blank');\n")
                .append("      newWin.document.write(`\n")
                .append("        <html>\n")
                .append("        <head><title>${").append(condition).append(".name}</title></head>\n")
                .append("        <body>\n")
                .append("          <h2>${").append(condition).append(".name}</h2>\n")
                .append("          <img src='${").append(condition).append(".source}' alt='${").append(condition).append(".name}' style='width:300px; display:block; margin-bottom:10px;'>\n")
                .append("          <p>${").append(condition).append(".details}</p>\n")
                .append("        </body>\n")
                .append("        </html>`);\n")
                .append("      newWin.document.close();\n")
                .append("    };\n")
                .append("  } else {\n")
                .append("    container.style.display = 'none';\n")
                .append("  }\n")
                .append("}\n");

            return Generator.of(html.toString(), js.toString());
        }

        return Generator.empty();
    }


}
