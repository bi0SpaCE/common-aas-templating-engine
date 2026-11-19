# AAS Templating Language Grammar

## Overview
This grammar defines the AAS (Asset Administration Shell) templating language for parsing expressions at runtime.

> [!NOTE]
> please refer to the [grammar file](src/main/congocc/grammar.ccc) for the current version.


## Syntax Definition

### Expression Rules

**Expression** ::= PrimaryExpression  
	           | Constant  
	           | FunctionCall  
	           | UnaryOperator Expression  
	           | Expression BinaryOperator Expression  
	           | ForEach  

**PrimaryExpression** ::= AASReference  
                      | ServiceCall  
                      | Expression "?" Expression ":" Expression  
                      | "(" Expression ")"  

**AASReference** ::= "${" ("this" | "process" | "batch" | "dpp" | "var" ) ":" AttributePath "}"  

**ServiceCall** ::= "${service:" Identifier "(" [ NamedArgumentList ] ")" ":" AttributePath "}"  

**FunctionCall** ::= ( Identifier "(" [ ArgumentList ] ")" ) | BuiltInCall  

**BuiltInCall** ::= "YEAR" "(", Expression ")"  
                 | "MONTH" "(", Expression ")"  
                 | "DAY" "(", Expression ")"  
                 | "HOURS" "(", Expression ")"  
                 | "MINUTES" "(", Expression ")"  
                 | "SECONDS" "(", Expression ")"  
                 | "NOW" "()"  
                 | "ID" "()"  
                 | … mix, max, avg, interval, concat, etc.  

**ForEach** ::= "foreach" IterationVariable "in" PrimaryExpression  

**NamedArgumentList** ::= Identifier "=" Expression { "," Identifier "=" Expression }  

**ArgumentList** ::= Expression { "," Expression }  

**Constant** ::= Number | StringLiteral | Boolean  

**UnaryOperator** ::= "!" | "-" | "~"  

**BinaryOperator** ::= "+" | "-" | "*" | "/" | ">" | ">=" | "=" | "<=" | "<" | "%" | "&" | "|"  

**Identifier** ::= Letters  

**AttributePath** ::= IdShortPath [ "#" AttributeName ]  

**IdShortPath** ::= /* as defined by AAS specification */  

**AttributeName** ::= Character { Character }  

**IterationVariable** ::= Variable [ "[" Variable ]" ]  

**Variable** ::= Letters  

### Terminal Symbols

**Boolean** ::= "true" | "false"  

**Zero** ::= "0"  

**NotZero** ::= "1" | "2" | "3" | "4" | "5" | "6" | "7" | "8" | "9"  

**Digit** ::= Zero | NotZero  

**Integer** ::= ( [ "-" ] NotZero { Digit } ) | "0"  

**Number** ::= Integer "." Digit { Digit }  

**Letter** ::= [A-Z] | [a-z]  

**Letters** ::= Letter { Letter }  

**Character** ::= Letter | Digit | "/" | "*" | "[" | "]" | "(" | ")" | " " | "_" | "@" | "#" | "\" | "+" | "-" | "." | "," | ":" | "$" | "^"  

**StringLiteral** ::= "'" { Character } "'"  

### Notes

- AASReference supports: `"this"`, `"process"`, `"batch"`, `"dpp"`, `"var"` prefixes
- Service calls use `${service:...}` syntax
- Ternary operator: `expression ? expression : expression`
- Built-in functions: YEAR, MONTH, DAY, HOURS, MINUTES, SECONDS, NOW, ID, mix, max, avg, interval, concat, etc.
- Uses `foreach` for iteration
