package SymbolTable.symbols;

import SymbolTable.symbols.*;
import java.util.*;

public class SymbolTable {
    private Map<String, Symbol> symbols;
    private int currentScope;
    private List<Map<String, Symbol>> scopes;

    public SymbolTable() {
        this.symbols = new HashMap<>();
        this.currentScope = 0;
        this.scopes = new ArrayList<>();
        this.scopes.add(new HashMap<>()); // Global scope
    }

    public void enterScope() {
        currentScope++;
        scopes.add(new HashMap<>());
    }

    public void exitScope() {
        if (currentScope > 0) {

            currentScope--;
        }
    }

    public void define(Symbol symbol) {
        scopes.get(currentScope).put(symbol.getName(), symbol);
    }

    public Symbol lookup(String name) {
        for (int i = currentScope; i >= 0; i--) {
            Symbol symbol = scopes.get(i).get(name);
            if (symbol != null) {
                return symbol;
            }
        }
        return null;
    }
    public Symbol lookupG(String name) {
        for (Map<String, Symbol> scope : scopes) {
            Symbol symbol = scope.get(name);
            if (symbol != null) {
                return symbol;
            }
        }
        return null;
    }
    public boolean isDefinedInCurrentScope(String name) {
        return scopes.get(currentScope).containsKey(name);
    }

    public int getCurrentScope() {
        return currentScope;
    }

    // Semantic error checking methods
    public boolean checkVariableDeclaration(String name) {
        return lookup(name) != null && lookup(name).isVariable();
    }

    public boolean checkFunctionDeclaration(String name) {
        return lookup(name) != null && lookup(name).isFunction();
    }

    public boolean checkComponentSelector(String selector) {
        for (Map<String, Symbol> scope : scopes) {
            for (Symbol symbol : scope.values()) {
                if (symbol.isComponent()) {
                    ComponentSymbol component = (ComponentSymbol) symbol;
                    if (component.getSelector().equals(selector)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean checkFunctionParameters(String functionName, List<String> paramTypes) {
        Symbol symbol = lookupG(functionName);


        if (symbol != null && symbol.isFunction()) {
            FunctionSymbol function = (FunctionSymbol) symbol;
            List<ParameterSymbol> parameters = function.getParameters();
//            System.out.println(paramTypes.size());
//            System.out.print(parameters.size());
            if (parameters.size() != paramTypes.size()) {

                return false;
            }


            return true;
        }
        return false;
    }

    public void print() {
        System.out.println("\n========== SYMBOL TABLE ==========\n");
        for (int i = 0; i < scopes.size(); i++) {
            System.out.println(" Scope Level: " + i);
            System.out.println("--------------------------------------------");
            System.out.printf("%-15s %-15s %-15s\n", "Name", "Type", "Details");

            Map<String, Symbol> scope = scopes.get(i);
            for (Symbol symbol : scope.values()) {
                String name = symbol.getName();
                String type = symbol.getType();
                String details = "";

                if (symbol instanceof VariableSymbol var) {
                    details = "initialized=" + var.isInitialized();
                } else if (symbol instanceof FunctionSymbol func) {
                    String params = func.getParameters().stream()
                            .map(p -> p.getName() + ":" + p.getType() + (p.isOptional() ? "?" : ""))
                            .reduce((a, b) -> a + ", " + b).orElse("no params");
                    details = "returns=" + func.getReturnType() + ", params=[" + params + "]";
                } else if (symbol instanceof ComponentSymbol comp) {
                    details = "selector=" + comp.getSelector();
                    if (comp.getTemplateUrl() != null)
                        details += ", templateUrl=" + comp.getTemplateUrl();
                    if (comp.getStyleUrls() != null)
                        details += ", styleUrls=" + comp.getStyleUrls();
                } else if (symbol instanceof ClassSymbol) {
                    details = "class declaration";
                }

                System.out.printf("%-15s %-15s %-15s\n", name, type, details);
            }

            System.out.println("--------------------------------------------\n");
        }

        System.out.println("============================================\n");
    }



} 