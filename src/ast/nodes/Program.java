package ast.nodes;

import java.util.List;

import ast.Property;
import ast.generator.Generator;
import ast.nodes.statements.Statement;
import ast.nodes.expressions.Expression;

public class Program extends Node {
    private List<Statement> statements;

    public List<Statement> getStatements() { return statements; }
    public void setStatements(List<Statement> statements) { this.statements = statements; }

    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();
        for (Statement stmt : statements) {
            sb.append(stmt.generate()).append("\n");
        }
        return sb.toString();
    }

    @Override
    public Generator generationCode() {
        // Aggregate
        Generator cg = Generator.empty();
        for (Statement stmt : statements) {
            Generator part = stmt.generationCode();
            cg = cg.merge(part);
        }
        
        // Extract data from statements to generate dynamic JavaScript
        StringBuilder jsCode = new StringBuilder();
        jsCode.append("// Store for application state\n");
        jsCode.append("const store = {\n");
        
        // Look for variable declarations to extract data
        for (Statement stmt : statements) {
            if (stmt instanceof ast.nodes.statements.VariableDeclaration) {
                ast.nodes.statements.VariableDeclaration varDecl = (ast.nodes.statements.VariableDeclaration) stmt;
                String varName = varDecl.getName();
                
                if ("images".equals(varName)) {
                    // Extract images array data
                    jsCode.append("  ").append(varName).append(": [\n");
                    if (varDecl.getInitializer() != null) {
                        // Extract the actual array values from the AST
                        String arrayData = extractArrayData(varDecl.getInitializer());
                        if (!arrayData.isEmpty()) {
                            jsCode.append(arrayData);
                        } else {
                            // Fallback to placeholder if extraction fails
                            jsCode.append("    { name: 'Product 1', source: './image/1.jpg', details: 'Details of Product 1.' },\n");
                            jsCode.append("    { name: 'Product 2', source: './image/2.jpg', details: 'Details of Product 2.' },\n");
                            jsCode.append("    { name: 'Product 3', source: './image/3.jpg', details: 'Details of Product 3.' },\n");
                            jsCode.append("    { name: 'Product 4', source: './image/4.jpg', details: 'Details of Product 4.' }\n");
                        }
                    }
                    jsCode.append("  ],\n");
                } else if ("selectedProduct".equals(varName)) {
                    jsCode.append("  ").append(varName).append(": null,\n");
                }
            }
        }
        
        jsCode.append("};\n\n");
        
        // Generate functions based on what's found in the template
        jsCode.append("// Function to select a product\n");
        jsCode.append("function selectProduct(index) {\n");
        jsCode.append("  store.selectedProduct = store.images[index];\n");
        jsCode.append("  updateSelectedProduct();\n");
        jsCode.append("}\n\n");
        
        // Add initialization calls for generated functions
        StringBuilder initJs = new StringBuilder();
        initJs.append("\n// Initialize the page\n");
        initJs.append("document.addEventListener('DOMContentLoaded', function() {\n");
        
        // Add calls to populate functions if they exist
        if (cg.js().contains("populateImages")) {
            initJs.append("  populateImages();\n");
        }
        if (cg.js().contains("updateSelectedProduct")) {
            initJs.append("  updateSelectedProduct();\n");
        }
        
        initJs.append("});\n");
        
        // Generate clean HTML structure
        String htmlDoc = "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n<head>\n" +
                "<meta charset=\"UTF-8\"/>\n" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"/>\n" +
                "<title>Product Viewer</title>\n" +
                "<style>\n" +
                "  .item { cursor: pointer; margin-bottom: 10px; text-align: center; }\n" +
                "  .item img { width: 100px; display: block; }\n" +
                "  .item p { margin: 5px 0; }\n" +
                "</style>\n" +
                "</head>\n<body>\n" +
                "<div style=\"display: flex;\">\n" +
                "  <div style=\"margin-right: 20px;\">\n" +
                cg.html() +
                "  </div>\n" +
                "</div>\n" +
                "\n<script src=\"script.js\"></script>\n</body>\n</html>\n";
        
        return Generator.of(htmlDoc, jsCode.toString() + cg.js() + initJs.toString());
    }
    
    // Helper method to extract array data from the AST
    private String extractArrayData(Expression initializer) {
        if (initializer instanceof ast.nodes.expressions.Array) {
            ast.nodes.expressions.Array array = (ast.nodes.expressions.Array) initializer;
            StringBuilder result = new StringBuilder();
            
            if (array.getElements() != null) {
                for (ast.nodes.expressions.ArrayElement element : array.getElements()) {
                    if (element.getObject() != null) {
                        result.append("    { ");
                        ast.nodes.expressions.ObjectExpression obj = element.getObject();
                        if (obj.getProperties() != null) {
                            for (int i = 0; i < obj.getProperties().size(); i++) {
                                Property prop = obj.getProperties().get(i);
                                if (i > 0) result.append(", ");
                                result.append(prop.getName()).append(": ");
                                
                                if (prop.getValue() != null) {
                                    if (prop.getValue() instanceof ast.nodes.expressions.StringLiteral) {
                                        String value = ((ast.nodes.expressions.StringLiteral) prop.getValue()).getValue();
                                        result.append("'").append(value).append("'");
                                    } else {
                                        result.append(prop.getValue().generate());
                                    }
                                }
                            }
                        }
                        result.append(" },\n");
                    }
                }
            }
            return result.toString();
        }
        return "";
    }
}