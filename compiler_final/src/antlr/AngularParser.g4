parser grammar AngularParser;

options { tokenVocab=AngularLexer; }

// Parser Rules
program
    : statement* EOF #Programs
    ;

statement
    : importStatement #ImportStmt
    | decorator #DecoratorStmt
    | componentDefinition #ComponentDefStmt
    | variableStatement #VarStmt
    | functionDeclaration #FuncDeclStmt
    | classDeclaration #ClassDeclStmt
    | interfaceDeclaration #InterfaceDeclStmt
    | exportStatement #ExportStmt
    | assignment SEMI #AssignStmt
    ;

assignment
    : Identifier DOT Identifier EQUAL expression #PropertyAssignment
    ;

decorator
    : AT_COMPONENT LPAREN LBRACE componentOptions RBRACE RPAREN #ComponentDecorator
    ;

componentDefinition
    : decorator block #ComponentDefinitions
    ;

componentOptions
    : componentPropertyList? #ComponentOption
    ;

componentPropertyList
    : componentProperty (commaComponentProperty)* COMMA? #ComponentPropertList
    ;

commaComponentProperty
    : COMMA componentProperty #CommaComponentProp
    ;

componentProperty
    : SELECTOR COLON StringLiteral #SelectorProp
    | TEMPLATE COLON template #TemplateProp
    | STYLES COLON (LBRACE? RBRACE?) #StylesProp
    | STANDALONE COLON TRUE #StandaloneProp
    | IMPORTS COLON array #ImportsProp
    ;

template
    : BACKTICK htmlContent? BACKTICK #TemplateLiteral
    ;

htmlContent
    : (htmlElement | interpolation | angularDirective | angularEvent | angularBinding)* #HtmlContents
    ;

angularDirective
    : NG_FOR EQUAL StringLiteral #NgForDirective
    | NG_IF EQUAL StringLiteral #NgIfDirective
    ;

htmlElement
    : divElement
    | pElement
    | imgElement
    | h2Element
    | genericElement
    ;

divElement
    : HTML_TAG_OPEN DIV_TAG HTML_TAG_CLOSE htmlContent? HTML_TAG_END DIV_TAG HTML_TAG_CLOSE #DivTag
    ;

pElement
    : HTML_TAG_OPEN P_TAG pAttributes* HTML_TAG_CLOSE htmlContent? HTML_TAG_END P_TAG HTML_TAG_CLOSE #PTag
    ;

imgElement
    : HTML_TAG_OPEN Identifier imgAttributes* HTML_SELF_CLOSING #ImgTag
    ;

imgAttributes
    : angularBinding #ImgBindingAttr
    | styleAttribute #ImgStyleAttr
    | srcAttribute #ImgSrcAttr
    | altAttribute #ImgAltAttr
    ;

angularBinding
    : BINDING EQUAL (angularExpression | StringLiteral)
    ;

angularExpression
    : Identifier (dotIdentifier)* #AngularExpr
    ;

dotIdentifier
    : DOT Identifier
    ;

styleAttribute
    : STYLE EQUAL StringLiteral #StyleAttr
    ;

srcAttribute
    : Src EQUAL angularExpression #SrcAttr
    ;

altAttribute
    : Alt EQUAL angularExpression #AltAttr
    ;

h2Element
    : HTML_TAG_OPEN H2_TAG htmlAttributes* HTML_TAG_CLOSE htmlContent? HTML_TAG_END H2_TAG HTML_TAG_CLOSE #H2Tag
    ;

genericElement
    : HTML_TAG_OPEN Identifier htmlAttributes* HTML_TAG_CLOSE htmlContent? HTML_TAG_END Identifier HTML_TAG_CLOSE #GenericTag
    ;

htmlAttributes
    : (angularDirective | angularEvent | angularBinding | styleAttribute | srcAttribute | altAttribute | StringLiteral) #HtmlAttr
    ;

divAttributes
    : (angularDirective | angularEvent | angularBinding | styleAttribute) #DivAttr
    ;

pAttributes
    : (angularBinding | interpolation | styleAttribute) #PAttr
    ;

h2Attributes
    : (angularBinding | interpolation | styleAttribute) #H2Attr
    ;

angularEvent
    : CLICK_EVENT EQUAL StringLiteral #ClickEvent
    ;

variableStatement
    : Identifier (COLON Identifier)? EQUAL (value | array | object) SEMI #VarDeclaration
    ;

array
    : ARRAY_START arrayElements? ARRAY_END #ArrayLiteral
    ;

arrayElements
    : arrayElement (commaArrayElement)* #ArrayElementList
    ;

commaArrayElement
    : COMMA arrayElement
    ;

arrayElement
    : object #ObjectElement
    | value  #ValueElement
    ;

object
    : LBRACE (property (commaProperty)*)? RBRACE #ObjectLiteral
    ;

commaProperty
    : COMMA property #CommaProp
    ;

property
    : (Identifier | StringLiteral) COLON value #ObjectProperty
    ;

value
    : StringLiteral #StringValue
    | NumberLiteral #NumberValue
    | BooleanLiteral #BooleanValue
    | object #ObjectValue
    | array #ArrayValue
    | Identifier #IdentifierValue
    ;

functionDeclaration
    : Identifier LPAREN parameterList? RPAREN block #FunctionDecl
    ;

interpolation
    : PROPERTY_BINDING
    ;

classDeclaration
    : CLASS Identifier LBRACE classBody* RBRACE
    ;

classBody
    : variableStatement #ClassVarStmt
    | functionDeclaration #ClassFuncDecl
    | constructorDeclaration #ClassConstructor
    ;

constructorDeclaration
    : CONSTRUCTOR LPAREN parameterList? RPAREN block #ConstructorDecl
    ;

interfaceDeclaration
    : INTERFACE Identifier LBRACE interfaceBody* RBRACE
    ;

interfaceBody
    : Identifier COLON type SEMI #InterfaceProperty
    ;

importStatement
    : IMPORT (importClause FROM StringLiteral)? SEMI #ImportDeclaration
    ;

importClause
    : (LBRACE importSpecifier (commaImportSpecifier)* RBRACE | Identifier)
    ;

commaImportSpecifier
    : COMMA importSpecifier #CommaImportSpec
    ;

importSpecifier
    : Identifier #ImportSpec
    ;

exportStatement
    : EXPORT (variableStatement | functionDeclaration | classDeclaration) #ExportDeclaration
    ;

expression
    : literal #LiteralExpr
    | Identifier #IdentifierExpr
    | propertyBinding #PropertyBindingExpr
    | twoWayBinding #TwoWayBindingExpr
    | ngDirective #NgDirectiveExpr
    | LPAREN expression RPAREN #ParenExpr
    ;

literal
    : StringLiteral #StringLiteral
    | NumberLiteral #NumberLiteral
    | BooleanLiteral #BooleanLiteral
    ;

propertyBinding
    : BINDING EQUAL StringLiteral
    ;

twoWayBinding
    : TWO_WAY_BINDING EQUAL StringLiteral
    ;

ngDirective
    : DIRECTIVE EQUAL StringLiteral
    ;

parameterList
    : Identifier COLON Identifier (commaParamterList)* #ParamList
    ;

commaParamterList
    : COMMA parameterList #CommaParam
    ;

type
    : Identifier ( Identifier (commaIdentifier)* )? #TypeAnnotation
    ;

commaIdentifier
    : COMMA Identifier #CommaType
    ;

expressionList
    : expression (commaExpression)* #ExprList
    ;

commaExpression
    : COMMA expression #CommaExpr
    ;

block
    : LBRACE statement* RBRACE #BlockStmt
    ;