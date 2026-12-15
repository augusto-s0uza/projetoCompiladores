package com.uepb.compiler;

import java.io.File;
import java.io.IOException;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import com.uepb.ExprLexer;
import com.uepb.ExprParser;
import com.uepb.gui.GuiVizualizerTask;
import com.uepb.interfaces.CompilerEngine;

public class Antlr4BasicExample implements CompilerEngine{

    @Override
    public void execute(File input, File output, boolean verbose) throws IOException {
        var charStream = CharStreams.fromPath(input.toPath());
        var lexer=new ExprLexer(charStream);
        var erros=new BaseErrorListener(){
            @Override
            public void syntaxError(
                Recognizer<?,?>recognizer,
                Object offendingSymbol,
                int line,
                int column,
                String message,
                RecognitionException error
            ){
                String fase= recognizer instanceof ExprLexer ? "léxico" : "sintático";
                throw new IllegalArgumentException(
                "Erro"+fase+"na linha"+line+",coluna"+(column+1)+": "+message);
            
            }
        };
        lexer.removeErrorListeners();
        lexer.addErrorListener(erros);
        var tokens=new CommonTokenStream(lexer);
        tokens.fill();
        var parser=new ExprParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(erros);
        var tree=parser.prog();
       

        NoAST ast=new ConstrutorAST().visit(tree);
        System.out.println("AST:");
        ast.imprimir(0);
        var analisador=new AnalisadorSemantico();
        analisador.analisar(ast);
        System.out.println("Análise concluída sem erros");
        System.out.println("Nota fiscal");
        var interpretador=new Interpretador();
        interpretador.executa(ast);
        if(verbose){
            var guiTask = new GuiVizualizerTask(parser, tree);
            guiTask.run();
        }
    }

}
