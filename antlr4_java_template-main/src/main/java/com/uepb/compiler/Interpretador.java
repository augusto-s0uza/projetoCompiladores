package com.uepb.compiler;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class Interpretador{
    private final Deque<Map<String,Object>> memoria=new ArrayDeque<>();
    private BigDecimal total=new BigDecimal("0.0");

    public Interpretador(){
        memoria.push(new HashMap<>());
    }
    private Map<String, Object>localizar(NoAST no){
        for (Map<String, Object> escopo:memoria){
            if (escopo.containsKey(no.texto())){
                return escopo;
            }
        }
        throw new IllegalArgumentException("Erro de execução em "+no.posicao()+": variável "+no.texto()+" não declarada");
    }

    private String moeda(BigDecimal valor){
        return "R$"+valor.toPlainString().replace('.',',');
    }

    private void registrarItem(String produto, BigDecimal preco){
        preco=preco.setScale(2, RoundingMode.HALF_UP);
        total=total.add(preco);
        System.out.println("Item registrado: "+produto+" - "+moeda(preco));
    }

    private void mostraTotal(){
        System.out.println("Total da compra: "+moeda(total));
    }

    private boolean iguais(Object a, Object b){
        if(a instanceof BigDecimal x && b instanceof BigDecimal y){
            return x.compareTo(y)==0;
        }
        return a.equals(b);
    }

    private Object avalia(NoAST no){
        String texto=no.texto();
        return switch (no.classe()){
            case INTEIRO, DECIMAL -> new BigDecimal (texto);
            case TEXTO -> texto.substring(1,texto.length()-1);
            case VARIAVEL -> localizar(no).get(texto);
            case UNARIO ->{
                BigDecimal valor=(BigDecimal) avalia(no.filho(0));
                yield texto.equals('-') ? valor.negate() : valor;
            }
            case BINARIO -> avaliaBinario(no);
            default -> throw new IllegalArgumentException("Erro de execução em "+no.posicao());

        };

    }

    private Object avaliaBinario(NoAST no){
        Object esquerda=avalia(no.filho(0));
        Object direita=avalia(no.filho(1));
        String op=no.texto();
        if (op.equals("==")){
            return iguais(esquerda,direita);
        }
        if (op.equals("!=")){
            return !iguais(esquerda,direita);
        }
        BigDecimal a=(BigDecimal)esquerda;
        BigDecimal b=(BigDecimal)direita;
        if (op.equals("/") && b.signum()==0){
            throw new ArithmeticException("Erro de execução em "+no.posicao()+": divisão por zero");
        }
        return switch(op){
            case "+" -> a.add(b);
            case "-" -> a.subtract(b);
            case "*" -> a.multiply(b);
            case "/" -> a.divide(b, MathContext.DECIMAL128);
            case ">" -> a.compareTo(b)>0;
            case "<" -> a.compareTo(b)<0;
            case ">=" -> a.compareTo(b)>=0;
            case "<=" -> a.compareTo(b)<=0;
            default -> throw new IllegalArgumentException("Erro de execução em "+no.posicao()+": operador binário desconhecido");

        };
        





    }
    public void executa(NoAST no){
        switch (no.classe()){
            case PROGRAMA -> no.filhos().forEach(this::executa);
            case BLOCO ->{
                memoria.push(new HashMap<>());
                try{
                    no.filhos().forEach(this::executa);
                }finally{
                    memoria.pop();
                }
            }
            case DECLARACAO ->{
                Object valor=avalia(no.filho(1));
                memoria.peek().put(no.texto(),valor);
                
            }

            case ATRIBUICAO->{
                Object valor=avalia(no.filho(0));
                localizar(no).put(no.texto(),valor);
            }

            case SE->{
                if((boolean) avalia(no.filho(0))){
                    executa(no.filho(1));
                } 
                else if(no.filhos().size()==3){
                    executa(no.filho(2));
                }
            }
            case ENQUANTO->{
                while((boolean) avalia(no.filho(0))){
                    executa(no.filho(1));
                }
            }
            case ITEM->{
                String produto=(String) avalia(no.filho(0));
                BigDecimal preco=(BigDecimal) avalia(no.filho(1));
                registrarItem(produto,preco);
            }
            case TOTAL ->mostraTotal();
            default -> throw new IllegalArgumentException("Erro de execução em "+no.posicao()+": nó desconhecido");


         
    }







}}
