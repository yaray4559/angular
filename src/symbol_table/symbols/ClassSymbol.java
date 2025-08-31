package symbol_table.symbols;

public class ClassSymbol extends  Symbol{
    public ClassSymbol(String name, String type, int scopeLevel) {
        super(name, type, scopeLevel);
    }

    @Override
    public boolean isVariable() {
        return false;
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
