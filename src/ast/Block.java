package AST;

import java.util.ArrayList;
import java.util.List;

public class Block extends Node {
    private List<Statement> statements;

    public Block() {
        this.statements=new ArrayList<Statement>();
    }
    // Constructor
    public Block( List<Statement> statements) {

        this.statements = statements;
    }

    // Getters and Setters
    public List<Statement> getStatement() {
        return statements;
    }

    public void setStatement(List<Statement> statements) {
        this.statements = statements;
    }

    // Add a single member
    public void addMember(Statement member) {
        this.statements.add(member);
    }

    // Remove a member
    public boolean removeMember(Statement member) {
        return this.statements.remove(member);
    }


    @Override
    public String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        for (Statement stmt : statements) {
            sb.append(stmt.generate()).append("\n");

        }
        sb.append("}");
        return sb.toString();
    }

    @Override
    public Response generationCode() {
        StringBuilder js = new StringBuilder();
        Response cg = Response.empty();
       cg= cg.merge( new Response("","{"));
        for (Statement stmt : statements) {

            cg = cg.merge(stmt.generationCode());
            if(stmt instanceof AssignmentStat){

                String v=((AssignmentStat) stmt).getLeft();

                js.append("update").append( v.substring(5,v.length()).substring(0, 1).toUpperCase())
                        .append( v.substring(5,v.length()).substring(1)).append("(); \n");
            }
        }
       cg= cg.merge( new Response("",js+"}"));
        return cg;
    }
}