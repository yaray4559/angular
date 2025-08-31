package AST;

public class ForStat extends Statement {
    private String iterator;
    private Expression collection;
    private Node body;

    // Getters and setters

    @Override
    public String generate() {
        return "for (let " + iterator + " of " + collection.generate() + ") " + body.generate();
    }
}