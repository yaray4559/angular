package symbol_table.symbols;

import java.util.ArrayList;
import java.util.List;

public class FunctionSymbol extends Symbol {
    private List<ParameterSymbol> parameters;
    private String returnType;
    private boolean hasReturnStatement;

    public FunctionSymbol(String name, String returnType, int scopeLevel) {
        super(name, "function", scopeLevel);
        this.parameters = new ArrayList<>();
        this.returnType = returnType;
        this.hasReturnStatement = false;
    }

    public void addParameter(ParameterSymbol param) {
        parameters.add(param);
    }

    public List<ParameterSymbol> getParameters() {
        return parameters;
    }

    public String getReturnType() {
        return returnType;
    }

    public void setHasReturnStatement(boolean hasReturn) {
        this.hasReturnStatement = hasReturn;
    }

    public boolean hasReturnStatement() {
        return hasReturnStatement;
    }

    @Override
    public boolean isVariable() {
        return false;
    }

    @Override
    public boolean isFunction() {
        return true;
    }

    @Override
    public boolean isComponent() {
        return false;
    }
} 