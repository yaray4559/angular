package symbol_table.symbols;

public class VariableSymbol extends Symbol {
    private boolean isInitialized;

    public VariableSymbol(String name, String type, int scopeLevel) {
        super(name, type, scopeLevel);
        this.isInitialized = false;
    }

    public void setInitialized(boolean initialized) {
        isInitialized = initialized;
    }

    public boolean isInitialized() {
        return isInitialized;
    }

    @Override
    public boolean isVariable() {
        return true;
    }

    @Override
    public boolean isFunction() {
        return false;
    }

    @Override
    public boolean isComponent() {
        return false;
    }
} 