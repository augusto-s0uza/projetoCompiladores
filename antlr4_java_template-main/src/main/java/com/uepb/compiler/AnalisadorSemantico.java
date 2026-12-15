package com.uepb.compiler;

public class AnalisadorSemantico {
    private final TabelaSimbolos tabelaSimbolos = new TabelaSimbolos();

    private boolean numerico(String tipo) {
        return tipo.equals("float") || tipo.equals("int");
    }

    private boolean compativel(String destino, String origem){
        return destino.equals(origem) || (destino.equals("float") && origem.equals("int"));
    }

    private IllegalArgumentException erroSemantico(NoAST no, String mensagem){
        return new IllegalArgumentException("Erro semântico em " + no.posicao() + ": " + mensagem);
    }

    private String tipoDe(NoAST no){
        return switch (no.classe()) {
            case INTEIRO -> "int";
            case DECIMAL -> "float";
            case TEXTO -> "string";
            case VARIAVEL -> tabelaSimbolos.buscar(no);
            case UNARIO -> tipoUnario(no);
            case BINARIO -> tipoBinario(no);
            default -> throw erroSemantico(no, "tipo desconhecido");
        };
    }

    private String tipoUnario(NoAST no){
        String tipo=tipoDe(no.filho(0));
        if(!numerico(tipo)){
            throw erroSemantico(no, "operador unário só pode ser aplicado a tipos numéricos");
        }
        return tipo;    
    }

    private String tipoBinario(NoAST no){
        String tipoEsq=tipoDe(no.filho(0));
        String tipoDir=tipoDe(no.filho(1));
        String operador=no.texto();
        if((operador.equals("==") || operador.equals("!=")) && tipoEsq.equals(tipoDir)){
            return "bool";  

        }
        if (!numerico(tipoEsq) || !numerico(tipoDir)){
            throw erroSemantico(no, "operador binário só pode ser aplicado a tipos numéricos");
        }
    return switch (operador) {
            case "+", "-", "*" -> tipoEsq.equals("float") || tipoDir.equals("float") ? "float" : "int";
            case "/" -> "float";
            case "<", "<=", ">", ">=","==","!=" -> "bool";
            default -> throw erroSemantico(no, "operador binário desconhecido");
        };        
}
private void verificaValor(NoAST no, String destino, NoAST valor){
    String origem=tipoDe(valor);
    if(!compativel(destino,origem)){
        throw erroSemantico(no, "atribuição de valor do tipo "+origem+" para variável do tipo "+destino);
    }
}

public void analisar(NoAST no){
    switch(no.classe()){
        case PROGRAMA ->
        no.filhos().forEach(this::analisar);
        case BLOCO ->{
            tabelaSimbolos.abrirEscopo();
            try{
                no.filhos().forEach(this::analisar);
            }finally{
                tabelaSimbolos.fecharEscopo();
            }
        }
        case DECLARACAO ->{
            String tipo=no.filho(0).texto();
            verificaValor(no, tipo, no.filho(1));
            tabelaSimbolos.declarar(no, tipo);
        }
        case ATRIBUICAO ->{
            String tipo=tabelaSimbolos.buscar(no);
            verificaValor(no, tipo, no.filho(0));
        }
        case SE, ENQUANTO ->{
            if(!tipoDe(no.filho(0)).equals("bool")){
                throw erroSemantico(no, "condição deve ser do tipo bool");
            }
            for (int i=1; i<no.filhos().size(); i++){
                analisar(no.filho(i));
            }
    }
    case ITEM ->{
        if(!tipoDe(no.filho(0)).equals("string")){
            throw erroSemantico(no, "Nome do produto deve ser do tipo string");
        }
        if(!numerico(tipoDe(no.filho(1)))){
            throw erroSemantico(no, "Valor do produto deve ser do tipo numérico");
        }
    }
    case TOTAL->{

    }
    default ->throw erroSemantico(no, "Comando desconhecido");
    }
}
}