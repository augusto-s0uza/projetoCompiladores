package com.uepb.compiler;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class TabelaSimbolos {
    private final Deque<Map<String, String>> pilhaEscopos=new ArrayDeque<>();

    public TabelaSimbolos(){
        abrirEscopo();
    }

    public void abrirEscopo(){
        pilhaEscopos.push(new HashMap<>());
    }

    public void fecharEscopo(){
        pilhaEscopos.pop();
    }

    public void declarar(NoAST no, String tipo){
        String nome=no.texto();
        Map<String, String> escopoAtual=pilhaEscopos.peek();
        if (escopoAtual.containsKey(nome)){
            throw new IllegalArgumentException("Erro semântico em " + no.posicao() + ": variável "+nome+" já declarada no escopo atual");
        }
        escopoAtual.put(nome, tipo);

    }

    public String buscar(NoAST no){
        String nome=no.texto();
        for (Map<String, String> escopo: pilhaEscopos){
            if (escopo.containsKey(nome)){
                return escopo.get(nome);
            }
        }
        throw new IllegalArgumentException("Erro semântico em " + no.posicao() + ": variável "+nome+" não declarada");
    }

    
}
