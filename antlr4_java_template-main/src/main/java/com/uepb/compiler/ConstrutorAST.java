package com.uepb.compiler;
import com.uepb.ExprBaseVisitor;
import com.uepb.ExprParser;
import static com.uepb.compiler.NoAST.Classe.BINARIO;
import static com.uepb.compiler.NoAST.Classe.BLOCO;
import static com.uepb.compiler.NoAST.Classe.DECIMAL;
import static com.uepb.compiler.NoAST.Classe.DECLARACAO;
import static com.uepb.compiler.NoAST.Classe.ENQUANTO;
import static com.uepb.compiler.NoAST.Classe.INTEIRO;
import static com.uepb.compiler.NoAST.Classe.ITEM;
import static com.uepb.compiler.NoAST.Classe.PROGRAMA;
import static com.uepb.compiler.NoAST.Classe.ATRIBUICAO;
import static com.uepb.compiler.NoAST.Classe.SE;
import static com.uepb.compiler.NoAST.Classe.TEXTO;
import static com.uepb.compiler.NoAST.Classe.TIPO;
import static com.uepb.compiler.NoAST.Classe.TOTAL;
import static com.uepb.compiler.NoAST.Classe.UNARIO;
import static com.uepb.compiler.NoAST.Classe.VARIAVEL;

public class ConstrutorAST extends ExprBaseVisitor<NoAST> {

    @Override
    public NoAST visitProg(ExprParser.ProgContext ctx){
        var comandos=ctx.comando().stream().map(this::visit).toList();
        return new NoAST(PROGRAMA, ctx.getStart(), comandos);
    }

    @Override
    public NoAST visitComando(ExprParser.ComandoContext ctx){
        return visit(ctx.getChild(0));
    }

    @Override
    public NoAST visitBloco (ExprParser.BlocoContext ctx){
        var comandos=ctx.comando().stream().map(this::visit).toList();
        return new NoAST(BLOCO, ctx.getStart(), comandos);
    }

    @Override
    public NoAST visitDeclaracao(ExprParser.DeclaracaoContext ctx){
        var tipo=new NoAST (TIPO, ctx.tipo().getStart());
        return new NoAST(DECLARACAO, ctx.ID().getSymbol(), tipo, visit(ctx.expr()));
       
    }

    @Override
    public NoAST visitAtribuicao(ExprParser.AtribuicaoContext ctx){
        return new NoAST(ATRIBUICAO, ctx.ID().getSymbol(), visit(ctx.expr()));
    }

    @Override
    public NoAST visitCondicional(ExprParser.CondicionalContext ctx){
        var teste=visit(ctx.condicao());
        var entao=visit(ctx.bloco(0));
        if (ctx.bloco().size()==2){
            return new NoAST(SE, ctx.getStart(), teste, entao, visit(ctx.bloco(1)));
        }
        return new NoAST(SE, ctx.getStart(), teste, entao);
    }
    @Override
    public NoAST visitRepeticao(ExprParser.RepeticaoContext ctx){
        return new NoAST(ENQUANTO, ctx.getStart(), visit(ctx.condicao()), visit(ctx.bloco()));
    }

    @Override
    public NoAST visitCondicao(ExprParser.CondicaoContext ctx){
        return new NoAST(BINARIO, ctx.op, visit(ctx.expr(0)), visit(ctx.expr(1)));
    }

    @Override
    public NoAST visitItem(ExprParser.ItemContext ctx){
        return new NoAST(ITEM, ctx.getStart(), visit(ctx.expr(0)), visit(ctx.expr(1)));
    }

    @Override
    public NoAST visitTotal(ExprParser.TotalContext ctx){
        return new NoAST(TOTAL, ctx.getStart());
    }

    @Override
    public NoAST visitExpr(ExprParser.ExprContext ctx){
        if (ctx.INT()!=null){
            return new NoAST (INTEIRO, ctx.getStart());
        }
        if (ctx.FLOAT()!=null){
            return new NoAST (DECIMAL, ctx.getStart());
        }
        if (ctx.TEXTO()!=null){
            return new NoAST (TEXTO, ctx.getStart());
        }
        if (ctx.ID()!=null){
            return new NoAST (VARIAVEL, ctx.getStart());
        }
        if (ctx.op==null){
            return visit(ctx.expr(0));
        }
        if (ctx.expr().size()==1){
            return new NoAST(UNARIO, ctx.op, visit(ctx.expr(0)));
        }
        return new NoAST(BINARIO, ctx.op, visit(ctx.expr(0)), visit(ctx.expr(1)));
    }

    
}
