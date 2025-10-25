package dsl;

import java_cup.runtime.*;
import dsl.ParserSymbols;
import static dsl.ParserSymbols.*;

interface sym {
    // Terminal symbols from ParserSymbols
    public static final int EOF = 0;
    public static final int CONFIG = 1;
    public static final int LET = 2;
    public static final int TEST = 3;
    public static final int GET = 4;
    public static final int POST = 5;
    public static final int PUT = 6;
    public static final int DELETE = 7;
    public static final int EXPECT = 8;
    public static final int STATUS = 9;
    public static final int HEADER = 10;
    public static final int BODY = 11;
    public static final int CONTAINS = 12;
    public static final int BASE_URL = 13;
    public static final int STRING_LITERAL = 14;
    public static final int NUMBER = 15;
    public static final int IDENTIFIER = 16;
    public static final int VARIABLE = 17;
    public static final int EQUALS = 18;
    public static final int LBRACE = 19;
    public static final int RBRACE = 20;
    public static final int SEMICOLON = 21;
}

%%

%class Lexer
%unicode
%cup
%line
%column

%{
    private Symbol symbol(int type) {
        return new Symbol(type, yyline + 1, yycolumn + 1);
    }

    private Symbol symbol(int type, Object value) {
        return new Symbol(type, yyline + 1, yycolumn + 1, value);
    }
%}

// White space and comments
LineTerminator = \r|\n|\r\n
WhiteSpace     = {LineTerminator} | [ \t\f]
Comment        = "//" [^\r\n]* {LineTerminator}?

// Keywords
CONFIG        = "config"
LET          = "let"
TEST         = "test"
GET          = "GET"
POST         = "POST"
PUT          = "PUT"
DELETE       = "DELETE"
EXPECT       = "expect"
STATUS       = "status"
HEADER       = "header"
BODY         = "body"
CONTAINS     = "contains"
BASE_URL     = "base_url"

// Literals
StringLiteral = \"([^\"]|\\.)*\"
Number        = [0-9]+
Identifier    = [a-zA-Z][a-zA-Z0-9_]*

%%

/* Keywords */
{CONFIG}        { return symbol(ParserSymbols.CONFIG); }
{LET}           { return symbol(ParserSymbols.LET); }
{TEST}          { return symbol(ParserSymbols.TEST); }
{GET}           { return symbol(ParserSymbols.GET); }
{POST}          { return symbol(ParserSymbols.POST); }
{PUT}           { return symbol(ParserSymbols.PUT); }
{DELETE}        { return symbol(ParserSymbols.DELETE); }
{EXPECT}        { return symbol(ParserSymbols.EXPECT); }
{STATUS}        { return symbol(ParserSymbols.STATUS); }
{HEADER}        { return symbol(ParserSymbols.HEADER); }
{BODY}          { return symbol(ParserSymbols.BODY); }
{CONTAINS}      { return symbol(ParserSymbols.CONTAINS); }
{BASE_URL}      { return symbol(ParserSymbols.BASE_URL); }

/* Literals */
{StringLiteral} { return symbol(ParserSymbols.STRING_LITERAL, yytext().substring(1, yytext().length() - 1)); }
{Number}        { return symbol(ParserSymbols.NUMBER, Integer.parseInt(yytext())); }
{Identifier}    { return symbol(ParserSymbols.IDENTIFIER, yytext()); }

/* Operators and delimiters */
"="            { return symbol(ParserSymbols.EQUALS); }
"{"            { return symbol(ParserSymbols.LBRACE); }
"}"            { return symbol(ParserSymbols.RBRACE); }
";"            { return symbol(ParserSymbols.SEMICOLON); }

/* Comments and whitespace */
{Comment}      { /* ignore */ }
{WhiteSpace}   { /* ignore */ }

/* Error fallback */
[^]            { throw new Error("Illegal character <" + yytext() + "> at line " + (yyline + 1) + ", column " + (yycolumn + 1)); }