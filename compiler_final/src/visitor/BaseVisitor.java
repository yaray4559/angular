package visitor;

import antlr.AngularParser;
import antlr.AngularParserBaseVisitor;
import ast.Property;
import ast.nodes.*;
import ast.nodes.Directives.NgDirective;
import ast.nodes.statements.*;
import ast.nodes.expressions.*;
import ast.nodes.components.*;
import ast.nodes.attributes.*;
import ast.nodes.html.*;
import ast.nodes.Bindings.*;
import ast.nodes.contents.*;
import ast.nodes.type.*;
import ast.nodes.Utility.*;
import symbol_table.*;
import symbol_table.symbols.*;

import java.util.*;

/**
 * Base visitor for Angular parser that builds the AST and performs semantic analysis.
 * This visitor extends the ANTLR-generated base visitor and implements the visitor pattern
 * for traversing the AST.
 */
public class BaseVisitor extends AngularParserBaseVisitor<Object> {
    public SymbolTable symbolTable;
    private List<SemanticError> errors;
    private String currentScope;
    private Stack<String> scopeStack;
    private Map<String, String> typeMap;


    public BaseVisitor() {
        this.symbolTable = new SymbolTable();
        this.errors = new ArrayList<>();
        this.currentScope = "global";
        this.scopeStack = new Stack<>();
        this.typeMap = new HashMap<>();

        initializeTypeMap();
    }

    private void initializeTypeMap() {
        typeMap.put("number", "number");
        typeMap.put("string", "string");
        typeMap.put("boolean", "boolean");
        typeMap.put("any", "any");
        typeMap.put("void", "void");
    }

    public List<SemanticError> getErrors() {
        return errors;
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }


    private void addError(SemanticError error) {
        errors.add(error);
    }

    private void enterScope(String scopeName) {
        symbolTable.enterScope();
        currentScope = scopeName;
        scopeStack.push(scopeName);
    }

    private void exitScope() {
        symbolTable.exitScope();
        scopeStack.pop();
        currentScope = scopeStack.isEmpty() ? "global" : scopeStack.peek();
    }

    private boolean isValidType(String type) {
        return typeMap.containsKey(type) || symbolTable.lookup(type) != null;
    }

    private boolean checkVariableRedeclaration(String name, int line, int column) {
        if (symbolTable.isDefinedInCurrentScope(name)) {
            addError(new AlreadyDeclaredError("Variable '" + name + "' already declared in this scope", line, column));
            return true;
        }
        return false;
    }


    @Override
    public Program visitProgram(antlr.AngularParser.ProgramContext ctx) {
        enterScope("global");

        Program program = new Program();
        program.setLine(ctx.getStart().getLine());
        program.setCol(ctx.getStart().getCharPositionInLine());

        List<Statement> statements = new ArrayList<>();
        for (antlr.AngularParser.StatementContext stmtCtx : ctx.statement()) {
            Statement stmt = (Statement) visit(stmtCtx);
            if (stmt != null) {
                statements.add(stmt);
            }
        }
        program.setStatements(statements);

        // symbolTable.print();


        exitScope();
        return program;
    }

    @Override
    public Statement visitStatement(antlr.AngularParser.StatementContext ctx) {
        Statement statement = null;

        // Determine the type of statement and visit the appropriate child node
        if (ctx.variableStatement() != null) {
            statement = (Statement) visit(ctx.variableStatement());
        } else if (ctx.functionDeclaration() != null) {
            statement = (Statement) visit(ctx.functionDeclaration());
        } else if (ctx.classDeclaration() != null) {
            statement = (Statement) visit(ctx.classDeclaration());
        } else if (ctx.interfaceDeclaration() != null) {
            statement = (Statement) visit(ctx.interfaceDeclaration());
        } else if (ctx.importStatement() != null) {
            statement = (Statement) visit(ctx.importStatement());
        } else if (ctx.exportStatement() != null) {
            statement = (Statement) visit(ctx.exportStatement());
        } else if (ctx.assignment() != null) {
            statement = (Statement) visitAssignment(ctx.assignment());
        } else if (ctx.componentDefinition() != null) {
            statement = (Statement) visitComponentDefinition(ctx.componentDefinition());
        } else if (ctx.decorator() != null) {
            statement = (Statement) visitDecorator(ctx.decorator());
        }


        return statement;
    }


    @Override
    public VariableDeclaration visitVariableStatement(antlr.AngularParser.VariableStatementContext ctx) {
        String varName = ctx.Identifier(0).getText();
        int line = ctx.getStart().getLine();
        int column = ctx.getStart().getCharPositionInLine();


        VariableDeclaration varDecl = new VariableDeclaration();
        varDecl.setLine(line);
        varDecl.setCol(column);
        varDecl.setName(varName);


        String secondIdentifier = "";
        if (ctx.Identifier().size() > 1 && ctx.Identifier(1) != null) {
            secondIdentifier = ctx.Identifier(1).getText();
        }


        String typeName = varDecl.getType() != null ? varDecl.getType().toString() : "any";
        VariableSymbol symbol = new VariableSymbol(varName, secondIdentifier, symbolTable.getCurrentScope());
        symbolTable.define(symbol);



        if (ctx.value() != null) {
            Expression initializer = (Expression) visit(ctx.value());
            varDecl.setInitializer(initializer);

        } else if (ctx.array() != null) {
            Expression initializer = (Expression) visit(ctx.array());
            varDecl.setInitializer(initializer);

        } else if (ctx.object() != null) {
            Expression initializer = (Expression) visit(ctx.object());
            varDecl.setInitializer(initializer);
        }

        return varDecl;
    }

    @Override
    public FunctionDeclaration visitFunctionDeclaration(antlr.AngularParser.FunctionDeclarationContext ctx) {
        String funcName = ctx.Identifier().getText();
        int line = ctx.getStart().getLine();
        int column = ctx.getStart().getCharPositionInLine();


        FunctionDeclaration funcDecl = new FunctionDeclaration();
        funcDecl.setLine(line);
        funcDecl.setCol(column);
        funcDecl.setName(funcName);


        if (symbolTable.isDefinedInCurrentScope(funcName)) {

            addError(new AlreadyDeclaredError(

                    "Function '" + funcName + "' already declared in this scope", line, column));
        } else {
            // Set the return type if specified
            enterScope("function_" + funcName);
            // Add the function to the symbol table
            FunctionSymbol funcSymbol = new FunctionSymbol(funcName, "any", symbolTable.getCurrentScope());
            if (ctx.parameterList() != null) {

                ParameterSymbol s = new ParameterSymbol(ctx.parameterList().Identifier(0).getText(), ctx.parameterList().Identifier(1).getText(), symbolTable.getCurrentScope(), true);

                funcSymbol.addParameter(s);

                for (AngularParser.CommaParamterListContext d : ctx.parameterList().commaParamterList()
                ) {
                    ParameterSymbol ssd = new ParameterSymbol(d.parameterList().Identifier(0).getText(), d.parameterList().Identifier(1).getText(), symbolTable.getCurrentScope(), true);
                    funcSymbol.addParameter(ssd);
                }

            }

            symbolTable.define(funcSymbol);
        }


        if (ctx.parameterList() != null) {
            ParameterList paramList = (ParameterList) visit(ctx.parameterList());
            funcDecl.setParameters(paramList);
        }

        if (ctx.block() != null) {
            Block body = (Block) visit(ctx.block());
            funcDecl.setBody(body);
        }

        exitScope();
        return funcDecl;
    }

    @Override
    public ClassDeclaration visitClassDeclaration(antlr.AngularParser.ClassDeclarationContext ctx) {
        String className = ctx.Identifier().getText();
        int line = ctx.getStart().getLine();
        int column = ctx.getStart().getCharPositionInLine();

        // Create the class declaration node
        ClassDeclaration classDecl = new ClassDeclaration();
        classDecl.setLine(line);
        classDecl.setCol(column);
        classDecl.setName(className);

        // Check for class redeclaration
        if (symbolTable.isDefinedInCurrentScope(className)) {

            addError(new AlreadyDeclaredError("Class '" + className + "' already declared in this scope", line, column));
        } else {
            Symbol classSymbol = new ClassSymbol(className, "class", symbolTable.getCurrentScope());
            symbolTable.define(classSymbol);
        }

        // Enter class scope
        enterScope("class_" + className);

        // Visit class body members
        List<Statement> members = new ArrayList<>();
        if (ctx.classBody() != null) {
            for (AngularParser.ClassBodyContext stmtCtx : ctx.classBody()) {
                Object visited = visit(stmtCtx);
                if (visited instanceof Statement) {
                    members.add((Statement) visited);
                }

                else if (visited instanceof List<?>) {
                    for (Object item : (List<?>) visited) {
                        if (item instanceof Statement) {
                            members.add((Statement) item);
                        }
                    }
                }
            }
        }

        classDecl.setMembers(members);

        // Exit class scope
        exitScope();

        return classDecl;
    }


    @Override
    public ParameterList visitParameterList(antlr.AngularParser.ParameterListContext ctx) {
        ParameterList paramList = new ParameterList();
        paramList.setLine(ctx.getStart().getLine());
        paramList.setCol(ctx.getStart().getCharPositionInLine());

        List<Parameter> parameters = new ArrayList<>();
        Parameter first = new Parameter();

        first.setName(ctx.Identifier(0).getText());
        first.setType(ctx.Identifier(1).getText());
        if (checkVariableRedeclaration(first.getName(), paramList.getLine(), paramList.getCol())) {

            addError(new AlreadyDeclaredError("The parameter" + first.getName() + "already defined", paramList.getLine(), paramList.getCol()));
        } else {
            // Add the parameter to the symbol table
            String typeName = first.getType() != null ? first.getType() : "any";
            ParameterSymbol symbol = new ParameterSymbol(first.getName(), typeName, symbolTable.getCurrentScope(), true);
            symbolTable.define(symbol);
        }
        parameters.add(first);
        if (ctx.commaParamterList() != null) {
            for (AngularParser.CommaParamterListContext paramCtx : ctx.commaParamterList()) {
                Parameter p = new Parameter();
                first.setName(paramCtx.parameterList().Identifier(0).getText());
                first.setType(paramCtx.parameterList().Identifier(1).getText());
                if (checkVariableRedeclaration(p.getName(), paramList.getLine(), paramList.getCol())) {
                    addError(new AlreadyDeclaredError("The parameter" + p.getName() + "already defined", paramList.getLine(), paramList.getCol()));


                } else {
                    // Add the parameter to the symbol table
                    String typeName = p.getType() != null ? p.getType() : "any";
                    ParameterSymbol symbol = new ParameterSymbol(p.getName(), typeName, symbolTable.getCurrentScope(), true);
                    symbolTable.define(symbol);
                }
                parameters.add(first);
            }
        }
        paramList.getParameters(parameters);

        return paramList;
    }

    @Override
    public Object visitCommaParamterList(AngularParser.CommaParamterListContext ctx) {
        return visitParameterList(ctx.parameterList());
    }

    @Override
    public Block visitBlock(antlr.AngularParser.BlockContext ctx) {
        Block block = new Block();
        block.setLine(ctx.getStart().getLine());
        block.setCol(ctx.getStart().getCharPositionInLine());

        // Enter block scope
        enterScope("block");

        List<Statement> statements = new ArrayList<>();
        if (ctx.statement() != null) {
            for (antlr.AngularParser.StatementContext stmtCtx : ctx.statement()) {
                Statement stmt = (Statement) visit(stmtCtx);
                if (stmt != null) {
                    statements.add(stmt);
                }
            }
        }
        block.setStatement(statements);

        exitScope();

        return block;
    }


    @Override
    public Type visitType(antlr.AngularParser.TypeContext ctx) {
        Type type = new Type();
        type.setLine(ctx.getStart().getLine());
        type.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.Identifier(0) != null) {
            type.setName(ctx.Identifier(0).getText());
        }

        List<Type> parameters = new ArrayList<>();
        if (ctx.Identifier(1) != null) {
            Type t = new Type();

            t.setName(ctx.Identifier(1).getText());
            parameters.add(t);
            if (ctx.commaIdentifier() != null) {
                for (AngularParser.CommaIdentifierContext o : ctx.commaIdentifier()) {
                    Type tt = new Type();
                    tt.setName(o.Identifier().getText());
                    parameters.add(tt);
                }
            }

        }
        type.setParameters(parameters);
        return type;
    }


    @Override
    public AssignmentStat visitAssignment(antlr.AngularParser.AssignmentContext ctx) {
        AssignmentStat assignment = new AssignmentStat();
        assignment.setLine(ctx.getStart().getLine());
        assignment.setCol(ctx.getStart().getCharPositionInLine());

        // Set the left-hand side (identifier)
        String varName = ctx.Identifier(0) + "." + ctx.Identifier(1);
        assignment.setLeft(varName);

        // Check if the variable is declared
        Symbol symbol = symbolTable.lookup(ctx.Identifier(1).getText());

        if (symbol == null) {
            addError(new UnDeclarationVarError("Variable '" + ctx.Identifier(1).getText() + "' not declared", ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine()));
        }

        // Set the right-hand side (expression)
        if (ctx.expression() != null) {
            Expression value = (Expression) visit(ctx.expression());
            assignment.setRight(value);

            // Type checking could be added here
        }


        return assignment;
    }


    @Override
    public HtmlElement visitHtmlElement(antlr.AngularParser.HtmlElementContext ctx) {
        HtmlElement element = null;
        if (ctx.divElement() != null) {
            element = visitDivElement(ctx.divElement());
        } else if (ctx.pElement() != null) {
            element = visitPElement(ctx.pElement());
        } else if (ctx.imgElement() != null) {
            element = visitImgElement(ctx.imgElement());
        } else if (ctx.h2Element() != null) {
            element = visitH2Element(ctx.h2Element());
        } else if (ctx.genericElement() != null) {
            element = visitGenericElement(ctx.genericElement());
        }

        return element;
    }

    @Override
    public DivElement visitDivElement(antlr.AngularParser.DivElementContext ctx) {
        DivElement div = new DivElement();
        div.setLine(ctx.getStart().getLine());
        div.setCol(ctx.getStart().getCharPositionInLine());


        if (ctx.htmlContent() != null) {
            List<HtmlContent> c = new ArrayList<>();
            HtmlContent content = (HtmlContent) visitHtmlContent(ctx.htmlContent());
            c.add(content);
            div.setContents(c);
        }


        return div;
    }

    @Override
    public PElement visitPElement(antlr.AngularParser.PElementContext ctx) {
        PElement p = new PElement();
        p.setLine(ctx.getStart().getLine());
        p.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.pAttributes() != null) {
            List<HtmlAttribute> attributes = new ArrayList<>();
            for (AngularParser.PAttributesContext att : ctx.pAttributes()) {
                HtmlAttribute d = (HtmlAttribute) visitPAttributes(att);
                attributes.add(d);
            }
            p.setAttributes(attributes);
        }

        if (ctx.htmlContent() != null) {
            List<HtmlContent> content = visitHtmlContent(ctx.htmlContent());
            p.setContents(content);
        }


        return p;
    }

    @Override
    public ImgElement visitImgElement(antlr.AngularParser.ImgElementContext ctx) {
        ImgElement img = new ImgElement();
        img.setLine(ctx.getStart().getLine());
        img.setCol(ctx.getStart().getCharPositionInLine());

        List<HtmlAttribute> attrs = new ArrayList<>();
        for (antlr.AngularParser.ImgAttributesContext attrCtx : ctx.imgAttributes()) {
            HtmlAttribute attr = visitImgAttributes(attrCtx);
            attrs.add(attr);
        }
        img.setAttributes(attrs);


        return img;
    }

    @Override
    public H2Element visitH2Element(antlr.AngularParser.H2ElementContext ctx) {
        H2Element h2 = new H2Element();
        h2.setLine(ctx.getStart().getLine());
        h2.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.htmlAttributes() != null) {
            List<HtmlAttribute> attrs = new ArrayList<>();
            for (AngularParser.HtmlAttributesContext att : ctx.htmlAttributes()) {
                HtmlAttribute h = visitHtmlAttributes(att);
                attrs.add(h);
            }
            h2.setAttributes(attrs);
        }

        if (ctx.htmlContent() != null) {
            List<HtmlContent> content = visitHtmlContent(ctx.htmlContent());
            h2.setContents(content);
        }


        return h2;
    }

    @Override
    public GenericElement visitGenericElement(antlr.AngularParser.GenericElementContext ctx) {
        GenericElement elem = new GenericElement(ctx.Identifier(0).getText());
        elem.setLine(ctx.getStart().getLine());
        elem.setCol(ctx.getStart().getCharPositionInLine());
        elem.setTagName(ctx.Identifier(0).getText());

        if (ctx.htmlAttributes() != null) {
            List<HtmlAttribute> attrs = new ArrayList<>();
            for (AngularParser.HtmlAttributesContext att : ctx.htmlAttributes()) {
                HtmlAttribute h = visitHtmlAttributes(att);
                attrs.add(h);
            }
            elem.setAttributes(attrs);
        }

        if (ctx.htmlContent() != null) {
            List<HtmlContent> content = visitHtmlContent(ctx.htmlContent());
            elem.setContents(content);
        }


        return elem;
    }


    @Override
    public HtmlAttribute visitImgAttributes(AngularParser.ImgAttributesContext ctx) {
        HtmlAttribute attributes = null;
        if (ctx.angularBinding() != null) {
            attributes = visitAngularBinding(ctx.angularBinding());
        } else if (ctx.styleAttribute() != null) {
            attributes = visitStyleAttribute(ctx.styleAttribute());
        } else if (ctx.srcAttribute() != null) {
            attributes = visitSrcAttribute(ctx.srcAttribute());
        } else if (ctx.altAttribute() != null) {
            attributes = visitAltAttribute(ctx.altAttribute());
        }
        return attributes;
    }

    @Override
    public HtmlAttribute visitDivAttributes(AngularParser.DivAttributesContext ctx) {
        HtmlAttribute attributes = null;
        if (ctx.angularBinding() != null) {
            attributes = visitAngularBinding(ctx.angularBinding());
        } else if (ctx.styleAttribute() != null) {
            attributes = visitStyleAttribute(ctx.styleAttribute());
        } else if (ctx.angularDirective() != null) {
            attributes = visitAngularDirective(ctx.angularDirective());
        } else if (ctx.angularEvent() != null) {
            attributes = visitAngularEvent(ctx.angularEvent());
        }
        return attributes;
    }

    @Override
    public HtmlAttribute visitPAttributes(AngularParser.PAttributesContext ctx) {
        HtmlAttribute attributes = null;
        if (ctx.angularBinding() != null) {
            attributes = visitAngularBinding(ctx.angularBinding());
        } else if (ctx.styleAttribute() != null) {
            attributes = visitStyleAttribute(ctx.styleAttribute());
        } else if (ctx.interpolation() != null) {
            attributes = visitInterpolation(ctx.interpolation());
        }
        return attributes;
    }

    @Override
    public HtmlAttribute visitH2Attributes(AngularParser.H2AttributesContext ctx) {
        HtmlAttribute attributes = null;
        if (ctx.angularBinding() != null) {
            attributes = visitAngularBinding(ctx.angularBinding());
        } else if (ctx.styleAttribute() != null) {
            attributes = visitStyleAttribute(ctx.styleAttribute());
        } else if (ctx.interpolation() != null) {
            attributes = visitInterpolation(ctx.interpolation());
        }
        return attributes;
    }


    @Override
    public Object visitCommaComponentProperty(AngularParser.CommaComponentPropertyContext ctx) {
        return super.visitCommaComponentProperty(ctx);
    }

    @Override
    public Object visitArrayElements(AngularParser.ArrayElementsContext ctx) {
        return super.visitArrayElements(ctx);
    }

    @Override
    public Object visitCommaArrayElement(AngularParser.CommaArrayElementContext ctx) {
        return super.visitCommaArrayElement(ctx);
    }

    @Override
    public Object visitCommaProperty(AngularParser.CommaPropertyContext ctx) {
        return super.visitCommaProperty(ctx);
    }

    @Override
    public Object visitClassBody(AngularParser.ClassBodyContext ctx) {
        return super.visitClassBody(ctx);
    }

    @Override
    public Object visitCommaImportSpecifier(AngularParser.CommaImportSpecifierContext ctx) {
        return super.visitCommaImportSpecifier(ctx);
    }

    @Override
    public NgDirective visitNgDirective(AngularParser.NgDirectiveContext ctx) {
        NgDirective ngDirective = new NgDirective();
        ngDirective.setType(ctx.DIRECTIVE().getText().replace("*", ""));
        ngDirective.setExpression(new StringLiteral(ctx.StringLiteral().getText().replace("\"", "")));
        return ngDirective;

    }

    @Override
    public Object visitCommaIdentifier(AngularParser.CommaIdentifierContext ctx) {
        return super.visitCommaIdentifier(ctx);
    }

    @Override
    public Object visitCommaExpression(AngularParser.CommaExpressionContext ctx) {
        return super.visitCommaExpression(ctx);
    }

    @Override
    public HtmlAttribute visitHtmlAttributes(AngularParser.HtmlAttributesContext ctx) {
        HtmlAttribute attributes = null;
        if (ctx.angularBinding() != null) {
            attributes = visitAngularBinding(ctx.angularBinding());
        } else if (ctx.styleAttribute() != null) {
            attributes = visitStyleAttribute(ctx.styleAttribute());
        } else if (ctx.angularDirective() != null) {
            attributes = visitAngularDirective(ctx.angularDirective());
        } else if (ctx.angularEvent() != null) {
            attributes = visitAngularEvent(ctx.angularEvent());
        } else if (ctx.srcAttribute() != null) {
            attributes = visitSrcAttribute(ctx.srcAttribute());
        } else if (ctx.altAttribute() != null) {
            attributes = visitAltAttribute(ctx.altAttribute());
        } else if (ctx.StringLiteral() != null) {
            StringAttribute n = new StringAttribute();
            n.setValue(ctx.StringLiteral().getText().replace("\"", ""));
            attributes = n;

        }
        return attributes;


    }

    @Override
    public AngularBinding visitAngularBinding(antlr.AngularParser.AngularBindingContext ctx) {
        AngularBinding binding = new AngularBinding();
        binding.setLine(ctx.getStart().getLine());
        binding.setCol(ctx.getStart().getCharPositionInLine());
        binding.setProperty(ctx.BINDING().getText().replace("[", "").replace("]", ""));
        // Set the expression
        if (ctx.angularExpression() != null) {
            Expression expression = (Expression) visitAngularExpression(ctx.angularExpression());
            binding.setExpression(expression);

            // Validate the expression
            // Additional semantic checks could be added here
        } else if (ctx.StringLiteral() != null) {
            Expression expression = new StringLiteral(ctx.StringLiteral().getText().replace("\"", ""));
            binding.setExpression(expression);

            // Validate the expression
            // Additional semantic checks could be added here
        }

        // Store the Angular binding node in the AST storage


        return binding;
    }

    /**
     * Visit a property binding node
     *
     * @param ctx The parse tree context
     * @return The PropertyBinding node representing the property binding
     */
    @Override
    public PropertyBinding visitPropertyBinding(antlr.AngularParser.PropertyBindingContext ctx) {
        PropertyBinding binding = new PropertyBinding();
        binding.setLine(ctx.getStart().getLine());
        binding.setCol(ctx.getStart().getCharPositionInLine());

        // Set the property name
        if (ctx.BINDING() != null) {
            binding.setProperty(ctx.BINDING().getText().replace("[", "").replace("]", ""));
        }

        // Set the expression
        if (ctx.StringLiteral() != null) {
            Expression expression = new StringLiteral(ctx.StringLiteral().getText().replace("\"", ""));
            binding.setExpression(expression);


        }


        return binding;
    }

    /**
     * Visit a two-way binding node
     *
     * @param ctx The parse tree context
     * @return The TwoWayBinding node representing the two-way binding
     */
    @Override
    public TwoWayBinding visitTwoWayBinding(antlr.AngularParser.TwoWayBindingContext ctx) {
        TwoWayBinding binding = new TwoWayBinding();
        binding.setLine(ctx.getStart().getLine());
        binding.setCol(ctx.getStart().getCharPositionInLine());

        // Set the property name
        if (ctx.TWO_WAY_BINDING() != null) {
            binding.setProperty(ctx.TWO_WAY_BINDING().getText().replace(")]", "").replace("[(", ""));
        }

        // Set the expression
        if (ctx.StringLiteral() != null) {
            Expression expression = new StringLiteral(ctx.StringLiteral().getText().replace("\"", ""));
            binding.setExpression(expression);


        }


        // Store the two-way binding node in the AST storage

        return binding;
    }

    /**
     * Visit an Angular event node
     *
     * @param ctx The parse tree context
     * @return The AngularEvent node representing the Angular event
     */
    @Override
    public AngularEvent visitAngularEvent(antlr.AngularParser.AngularEventContext ctx) {
        AngularEvent event = new AngularEvent();
        event.setLine(ctx.getStart().getLine());
        event.setCol(ctx.getStart().getCharPositionInLine());

        // Set the event name
        if (ctx.CLICK_EVENT() != null) {
            event.setEventName(ctx.CLICK_EVENT().getText().replace("(", "").replace(")", ""));
        }

        // Set the expression
        if (ctx.StringLiteral() != null) {
            String input = ctx.StringLiteral().getText();
            input = input.replace("\"", "");
            String functionName = input.replaceAll("\\(.*", ""); // removes everything after '('
            String paramsString = input.replaceAll(".*\\(", "").replaceAll("\\)", ""); // get string inside parentheses

            // Split parameters by comma
            String[] params = paramsString.trim().isEmpty() ? new String[0] : paramsString.split(",");

            Symbol d = symbolTable.lookupG(functionName);

            if (d == null) {

                addError(new UnDeclarationFunctionError("Function   " + functionName + " Not declared", ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine()));
            } else if (!symbolTable.checkFunctionParameters(functionName, List.of(params))) {

                addError(new ParametersError("Function   " + functionName + " Parameter  Mismatch", ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine()));

            }
            Expression expression = new StringLiteral(ctx.StringLiteral().getText());
            event.setHandlerExpression(expression);


        }

        return event;
    }

    /**
     * Visit a component definition node
     *
     * @param ctx The parse tree context
     * @return The ComponentDefinition node representing the component definition
     */
    @Override
    public ComponentStatement visitComponentDefinition(antlr.AngularParser.ComponentDefinitionContext ctx) {
        ComponentStatement component = new ComponentStatement();
        component.setLine(ctx.getStart().getLine());
        component.setCol(ctx.getStart().getCharPositionInLine());
        component.setDecorator(visitDecorator(ctx.decorator()));
        component.setBody(visitBlock(ctx.block()));

        return component;
    }


    @Override
    public ComponentProperty visitComponentProperty(antlr.AngularParser.ComponentPropertyContext ctx) {
        ComponentProperty property = new ComponentProperty();
        property.setLine(ctx.getStart().getLine());
        property.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.SELECTOR() != null) {
            property.setName(ctx.SELECTOR().getText());
            property.setValue(new StringLiteral(ctx.StringLiteral().getText().replace("\"", "")));
        } else if (ctx.STYLES() != null) {

        } else if (ctx.STANDALONE() != null) {
            property.setName(ctx.STANDALONE().getText());
            property.setValue(new BooleanLiteral(ctx.TRUE().getText()));
        } else if (ctx.IMPORTS() != null) {
            property.setName(ctx.IMPORTS().getText());
            property.setValue((Array) visitArray(ctx.array()));
        } else if (ctx.TEMPLATE() != null) {
            property.setName(ctx.TEMPLATE().getText());
            property.setValue((Template) visitTemplate(ctx.template()));
        }


        return property;
    }


    @Override
    public Value visitValue(antlr.AngularParser.ValueContext ctx) {
        Value value = new Value();
        value.setLine(ctx.getStart().getLine());
        value.setCol(ctx.getStart().getCharPositionInLine());

        // Set the value based on the type
        if (ctx.StringLiteral() != null) {
            value.setLiteral(new StringLiteral(ctx.StringLiteral().getText().replace("\"", "")));

        } else if (ctx.NumberLiteral() != null) {
            value.setLiteral(new NumberLiteral(ctx.NumberLiteral().getText()));
        } else if (ctx.BooleanLiteral() != null) {
            value.setLiteral(new NumberLiteral(ctx.BooleanLiteral().getText()));
        } else if (ctx.array() != null) {
            value.setArray(visitArray(ctx.array()));
        } else if (ctx.object() != null) {
            value.setObject(visitObject(ctx.object()));
        }

        return value;
    }


    @Override
    public Expression visitExpression(antlr.AngularParser.ExpressionContext ctx) {
        Expression expression = null;

        // Set the expression value based on the type
        if (ctx.Identifier() != null) {

            String varName = ctx.Identifier().getText();
            expression = new Identifier(varName);

            // Check if the variable is declared
            Symbol symbol = symbolTable.lookup(varName);
            if (symbol == null) {
                addError(new UnDeclarationVarError("Variable '" + varName + "' not declared", ctx.getStart().getLine(), ctx.getStart().getCharPositionInLine()));
            }
        } else if (ctx.literal() != null) {
            expression = visitLiteral(ctx.literal());
        } else if (ctx.propertyBinding() != null) {
            expression = visitPropertyBinding(ctx.propertyBinding());
        } else if (ctx.ngDirective() != null) {
            expression = visitNgDirective(ctx.ngDirective());
        } else if (ctx.twoWayBinding() != null) {
            expression = visitTwoWayBinding(ctx.twoWayBinding());
        } else if (ctx.expression() != null) {
            expression = visitExpression(ctx.expression());
        }
        // Store the expression node in the AST storage

        if (expression != null) {
            expression.setLine(ctx.getStart().getLine());
            expression.setCol(ctx.getStart().getCharPositionInLine());
        }

        return expression;
    }


    @Override
    public Literal visitLiteral(antlr.AngularParser.LiteralContext ctx) {
        Literal literal = new Literal();
        literal.setLine(ctx.getStart().getLine());
        literal.setCol(ctx.getStart().getCharPositionInLine());

        // Set the literal value based on the type
        if (ctx.StringLiteral() != null) {
            literal.setType("string");
            literal.setValue(ctx.StringLiteral().getText());
        } else if (ctx.NumberLiteral() != null) {
            literal.setType("number");
            literal.setValue(ctx.NumberLiteral().getText());
        } else if (ctx.BooleanLiteral() != null) {
            literal.setType("boolean");
            literal.setValue(ctx.BooleanLiteral().getText());
        }

        // Store the literal node in the AST storage


        return literal;
    }

    // ... [Previous methods like getErrors(), getSymbolTable(), etc.] ...

    @Override
    public Decorator visitDecorator(antlr.AngularParser.DecoratorContext ctx) {
        Decorator decorator = new Decorator();
        decorator.setLine(ctx.getStart().getLine());
        decorator.setCol(ctx.getStart().getCharPositionInLine());
        decorator.setDecoratorType(ctx.AT_COMPONENT().getText().replace("@", ""));
        if (ctx.AT_COMPONENT() != null) {

            if (ctx.componentOptions().componentPropertyList() != null) {
                if (ctx.componentOptions().componentPropertyList().componentProperty().SELECTOR() == null) {
                    addError(new InvalidComponentMismatchError("Property Selector not Found",
                            ctx.getStart().getLine(),
                            ctx.getStart().getCharPositionInLine()));
                }
                ComponentProperty property = visitComponentProperty(ctx.componentOptions().componentPropertyList().componentProperty());
                decorator.addProperty(property);
                if (ctx.componentOptions().componentPropertyList().commaComponentProperty() != null) {
                    for (AngularParser.CommaComponentPropertyContext p : ctx.componentOptions().componentPropertyList().commaComponentProperty()) {
                        ComponentProperty pp = visitComponentProperty(p.componentProperty());
                        decorator.addProperty(pp);
                    }
                }
            }
        }


        return decorator;
    }

    @Override
    public Template visitTemplate(antlr.AngularParser.TemplateContext ctx) {
        Template template = new Template();
        template.setLine(ctx.getStart().getLine());
        template.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.htmlContent() != null) {
            List<HtmlContent> content = visitHtmlContent(ctx.htmlContent());
            template.setContents(content);
        }


        return template;
    }

    @Override
    public List<HtmlContent> visitHtmlContent(antlr.AngularParser.HtmlContentContext ctx) {

        List<HtmlContent> nodes = new ArrayList<>();
        for (antlr.AngularParser.HtmlElementContext elemCtx : ctx.htmlElement()) {
            nodes.add((HtmlContent) visit(elemCtx));
        }
        for (antlr.AngularParser.InterpolationContext interpCtx : ctx.interpolation()) {
            nodes.add((HtmlContent) visit(interpCtx));
        }
        for (antlr.AngularParser.AngularDirectiveContext dirCtx : ctx.angularDirective()) {
            nodes.add((HtmlContent) visit(dirCtx));
        }
        for (antlr.AngularParser.AngularEventContext eventCtx : ctx.angularEvent()) {
            nodes.add((HtmlContent) visit(eventCtx));
        }
        for (antlr.AngularParser.AngularBindingContext bindCtx : ctx.angularBinding()) {
            nodes.add((HtmlContent) visit(bindCtx));
        }


        return nodes;
    }


    @Override
    public NgDirective visitAngularDirective(antlr.AngularParser.AngularDirectiveContext ctx) {
        NgDirective directive = new NgDirective();
        directive.setLine(ctx.getStart().getLine());
        directive.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.NG_FOR() != null) {
            directive.setType("ngFor");
            directive.setExpression(new StringLiteral(ctx.StringLiteral().getText()));
        } else if (ctx.NG_IF() != null) {
            directive.setType("ngIf");
            directive.setExpression(new StringLiteral(ctx.StringLiteral().getText()));
        }


        return directive;
    }

    @Override
    public Interpolation visitInterpolation(antlr.AngularParser.InterpolationContext ctx) {
        Interpolation interpolation = new Interpolation();
        interpolation.setLine(ctx.getStart().getLine());
        interpolation.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.PROPERTY_BINDING() != null) {
            interpolation.setExpression(new Identifier(ctx.PROPERTY_BINDING().getText().replace("{{", "").replace("}}", "")));
        }


        return interpolation;
    }

    @Override
    public ImportStatement visitImportStatement(antlr.AngularParser.ImportStatementContext ctx) {
        ImportStatement importStmt = new ImportStatement();
        importStmt.setLine(ctx.getStart().getLine());
        importStmt.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.importClause() != null) {
            ImportClause clause = (ImportClause) visitImportClause(ctx.importClause());
            importStmt.setClause(clause);
        }

        if (ctx.StringLiteral() != null) {
            importStmt.setSource(new StringLiteral(ctx.StringLiteral().getText().replace("\"", "")));
        }


        return importStmt;
    }

    @Override
    public ImportClause visitImportClause(antlr.AngularParser.ImportClauseContext ctx) {
        ImportClause clause = new ImportClause();
        clause.setLine(ctx.getStart().getLine());
        clause.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.Identifier() != null) {
            clause.setDefaultImport(ctx.Identifier().getText());
        } else if (ctx.importSpecifier() != null) {
            List<ImportSpecifier> ss = new ArrayList<>();
            ImportSpecifier specs = new ImportSpecifier();
            specs.setImportedName(ctx.importSpecifier().Identifier().getText());
            ss.add(specs);
            if (ctx.commaImportSpecifier() != null) {
                for (AngularParser.CommaImportSpecifierContext specCtx : ctx.commaImportSpecifier()) {
                    ImportSpecifier sp = new ImportSpecifier();
                    sp.setImportedName(ctx.importSpecifier().Identifier().getText());
                    ss.add(sp);
                }
            }
            clause.setNamedImports(ss);
        }


        return clause;
    }

    @Override
    public ImportSpecifier visitImportSpecifier(antlr.AngularParser.ImportSpecifierContext ctx) {
        ImportSpecifier spec = new ImportSpecifier();
        spec.setLine(ctx.getStart().getLine());
        spec.setCol(ctx.getStart().getCharPositionInLine());
        spec.setImportedName(ctx.Identifier().getText());


        return spec;
    }

    @Override
    public ExportStatement visitExportStatement(antlr.AngularParser.ExportStatementContext ctx) {
        ExportStatement exportStmt = new ExportStatement();
        exportStmt.setLine(ctx.getStart().getLine());
        exportStmt.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.variableStatement() != null) {
            exportStmt.setDeclaration((VariableDeclaration) visit(ctx.variableStatement()));
        } else if (ctx.functionDeclaration() != null) {
            exportStmt.setDeclaration((FunctionDeclaration) visitFunctionDeclaration(ctx.functionDeclaration()));
        } else if (ctx.classDeclaration() != null) {
            exportStmt.setDeclaration((ClassDeclaration) visit(ctx.classDeclaration()));
        }

        return exportStmt;
    }

    @Override
    public InterfaceDeclaration visitInterfaceDeclaration(antlr.AngularParser.InterfaceDeclarationContext ctx) {
        InterfaceDeclaration interfaceDecl = new InterfaceDeclaration();
        interfaceDecl.setLine(ctx.getStart().getLine());
        interfaceDecl.setCol(ctx.getStart().getCharPositionInLine());
        interfaceDecl.setName(ctx.Identifier().getText());

        List<InterfaceBody> members = new ArrayList<>();
        for (antlr.AngularParser.InterfaceBodyContext bodyCtx : ctx.interfaceBody()) {
            members.add(visitInterfaceBody(bodyCtx));
        }
        interfaceDecl.setMembers(members);


        return interfaceDecl;
    }

    @Override
    public InterfaceBody visitInterfaceBody(antlr.AngularParser.InterfaceBodyContext ctx) {
        InterfaceBody member = new InterfaceBody();
        member.setLine(ctx.getStart().getLine());
        member.setCol(ctx.getStart().getCharPositionInLine());
        member.setName(ctx.Identifier().getText());

        if (ctx.type() != null) {
            member.setType((Type) visit(ctx.type()));
        }

        return member;
    }

    @Override
    public ConstructorDeclaration visitConstructorDeclaration(antlr.AngularParser.ConstructorDeclarationContext ctx) {
        ConstructorDeclaration constructor = new ConstructorDeclaration();
        constructor.setLine(ctx.getStart().getLine());
        constructor.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.parameterList() != null) {
            ParameterList params = (ParameterList) visitParameterList(ctx.parameterList());
            constructor.setParameters(params);
        }

        if (ctx.block() != null) {
            Block body = (Block) visit(ctx.block());
            constructor.setBody(body);
        }


        return constructor;
    }

    @Override
    public Array visitArray(antlr.AngularParser.ArrayContext ctx) {
        Array array = new Array();
        array.setLine(ctx.getStart().getLine());
        array.setCol(ctx.getStart().getCharPositionInLine());

        List<ArrayElement> elements = new ArrayList<>();
        if (ctx.arrayElements() != null) {
            ArrayElement u = visitArrayElement(ctx.arrayElements().arrayElement());
            for (AngularParser.CommaArrayElementContext elemCtx : ctx.arrayElements().commaArrayElement()) {
                elements.add((ArrayElement) visitArrayElement(elemCtx.arrayElement()));
            }
            array.setElements(elements);
        }

        return array;
    }

    @Override
    public ArrayElement visitArrayElement(antlr.AngularParser.ArrayElementContext ctx) {
        ArrayElement element = new ArrayElement();
        element.setLine(ctx.getStart().getLine());
        element.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.object() != null) {
            element.setObject((ObjectExpression) visitObject(ctx.object()));
        } else if (ctx.value() != null) {
            element.setValue((Value) visit(ctx.value()));
        }


        return element;
    }

    @Override
    public ObjectExpression visitObject(antlr.AngularParser.ObjectContext ctx) {
        ObjectExpression object = new ObjectExpression();
        object.setLine(ctx.getStart().getLine());
        object.setCol(ctx.getStart().getCharPositionInLine());

        List<Property> properties = new ArrayList<>();
        Property x = visitProperty(ctx.property());
        properties.add(x);
        for (AngularParser.CommaPropertyContext propCtx : ctx.commaProperty()) {
            properties.add((Property) visitProperty(propCtx.property()));
        }
        object.setProperties(properties);


        return object;
    }

    @Override
    public Property visitProperty(antlr.AngularParser.PropertyContext ctx) {
        Property property = new Property();
        property.setLine(ctx.getStart().getLine());
        property.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.Identifier() != null) {
            property.setName(ctx.Identifier().getText());
        } else if (ctx.StringLiteral() != null) {
            property.setName(ctx.StringLiteral().getText().replace("\"", ""));
        }

        if (ctx.value() != null) {
            property.setValue((Value) visit(ctx.value()));
        }


        return property;
    }

    @Override
    public AngularExpression visitAngularExpression(antlr.AngularParser.AngularExpressionContext ctx) {
        AngularExpression expr = new AngularExpression();
        expr.setLine(ctx.getStart().getLine());
        expr.setCol(ctx.getStart().getCharPositionInLine());
        expr.setBase(ctx.Identifier().getText());

        List<String> dotIdentifiers = new ArrayList<>();
        for (antlr.AngularParser.DotIdentifierContext dotCtx : ctx.dotIdentifier()) {
            dotIdentifiers.add(dotCtx.Identifier().getText());
        }
        expr.setProperties(dotIdentifiers);


        return expr;
    }

    @Override
    public DotIdentifier visitDotIdentifier(antlr.AngularParser.DotIdentifierContext ctx) {
        DotIdentifier dotId = new DotIdentifier();
        dotId.setLine(ctx.getStart().getLine());
        dotId.setCol(ctx.getStart().getCharPositionInLine());
        dotId.setIdentifier(ctx.Identifier().getText());


        return dotId;
    }

    @Override
    public StyleAttribute visitStyleAttribute(antlr.AngularParser.StyleAttributeContext ctx) {
        StyleAttribute attr = new StyleAttribute();
        attr.setLine(ctx.getStart().getLine());
        attr.setCol(ctx.getStart().getCharPositionInLine());

        attr.setValue(ctx.StringLiteral().getText().replace("\"", ""));


        return attr;
    }

    @Override
    public SrcAttribute visitSrcAttribute(antlr.AngularParser.SrcAttributeContext ctx) {
        SrcAttribute attr = new SrcAttribute();
        attr.setLine(ctx.getStart().getLine());
        attr.setCol(ctx.getStart().getCharPositionInLine());

        if (ctx.angularExpression() != null) {
            attr.setExpression(visitAngularExpression(ctx.angularExpression()));
        }


        return attr;
    }

    @Override
    public AltAttribute visitAltAttribute(antlr.AngularParser.AltAttributeContext ctx) {
        AltAttribute attr = new AltAttribute();
        attr.setLine(ctx.getStart().getLine());
        attr.setCol(ctx.getStart().getCharPositionInLine());
        if (ctx.angularExpression() != null) {
            attr.setAttribute(visitAngularExpression(ctx.angularExpression()));
        }
        return attr;
    }

    @Override
    public ExpressionList visitExpressionList(antlr.AngularParser.ExpressionListContext ctx) {
        List<Expression> e = new ArrayList<>();
        e.add(visitExpression(ctx.expression()));
        if (ctx.commaExpression() != null) {
            for (AngularParser.CommaExpressionContext v : ctx.commaExpression()
            ) {
                e.add(visitExpression(v.expression()));
            }
        }
        ExpressionList ex = new ExpressionList();
        ex.setExpressions(e);
        return ex;
    }
}