grammar Expr;

prog: comando+ EOF;

comando
    : declaracao
    | atribuicao
    | condicional
    | repeticao
    | item
    | total
    ;

declaracao : tipo ID '=' expr ';' ;
tipo : 'int' | 'float' | 'string' ;
atribuicao : ID '=' expr ';' ; 
condicional : 'if'  '(' condicao ')' bloco ('else' bloco)? ;
repeticao : 'while' '(' condicao ')' bloco ;
bloco : '{' comando* '}';
condicao :  expr op=('==' | '!=' | '<' | '<=' | '>' | '>=') expr ;
item : 'item' '(' expr ',' expr ')' ';' ;
total : 'total' '(' ')' ';' ;
expr
   : '(' expr ')' 
   | op=('+' | '-') expr
   | expr op=('*' | '/' ) expr
   | expr op=('+' | '-' ) expr
   | INT 
   | FLOAT 
   | TEXTO 
   | ID
   ;

INT : [0-9]+ ;
FLOAT : [0-9]+ '.' [0-9]+ ;
TEXTO : '"' ~["\r\n]* '"' ;
ID : [a-zA-Z_] [a-zA-Z_0-9]*;
COMENTARIO : '//' ~[\r\n]* -> skip ;
ESPACO : [ \t\r\n]+ -> skip ;