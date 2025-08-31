package symbol_table.symbols;

public class ParameterSymbol extends VariableSymbol {
    private boolean isOptional;

    public ParameterSymbol(String name, String type, int scopeLevel, boolean isOptional) {
        super(name, type, scopeLevel);
        this.isOptional = isOptional;
    }

    public boolean isOptional() {
        return isOptional;
    }
} 