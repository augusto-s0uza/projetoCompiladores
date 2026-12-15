package com.uepb.compiler;

import java.util.List;

import org.antlr.v4.runtime.Token;

public record NoAST(Classe classe, Token origem, List<NoAST> filhos) {

    public enum Classe {
        PROGRAMA,
        BLOCO,
        DECLARACAO,
        TIPO,
        ATRIBUICAO,
        SE,
        ENQUANTO,
        ITEM,
        TOTAL,
        INTEIRO,
        DECIMAL,
        TEXTO,
        VARIAVEL,
        UNARIO,
        BINARIO
    }

    public NoAST(Classe classe, Token origem, NoAST... filhos) {
        this(classe, origem, List.of(filhos));
    }

    public NoAST filho(int indice) {
        return filhos.get(indice);
    }

    public String texto() {
        return origem.getText();
    }

    public String posicao() {
        return "linha " + origem.getLine()
            + ", coluna " + (origem.getCharPositionInLine() + 1);
    }

    private String rotulo() {
        return switch (classe) {
            case PROGRAMA -> "Programa";
            case BLOCO -> "Bloco";
            case DECLARACAO -> "Declarar " + texto();
            case TIPO -> "Tipo " + texto();
            case ATRIBUICAO -> "Atribuir " + texto();
            case SE -> "Se (if)";
            case ENQUANTO -> "Enquanto (while)";
            case ITEM -> "Item";
            case TOTAL -> "Total";
            case INTEIRO -> "Inteiro " + texto();
            case DECIMAL -> "Decimal " + texto();
            case TEXTO -> "Texto " + texto();
            case VARIAVEL -> "Variável " + texto();
            case UNARIO -> "Unário " + texto();
            case BINARIO -> "Binário " + texto();
        };
    }

    public void imprimir(int nivel) {
        System.out.println("  ".repeat(nivel) + rotulo());

        for (int i = 0; i < filhos.size(); i++) {
            if (classe == Classe.SE && i > 0) {
                System.out.println("  ".repeat(nivel + 1)
                    + (i == 1 ? "Então" : "Senão"));

                filho(i).imprimir(nivel + 2);
            } else {
                filho(i).imprimir(nivel + 1);
            }
        }
    }
}