Compilador e interpretador para regras de compra
Como funciona
O projeto usa uma linguagem de domínio específico (DSL) para descrever compras em arquivos .cx. O comando item(nome, preco); registra um produto e soma seu preço ao valor da compra. O comando total(); exibe o valor acumulado.

O programa em Java usa o ANTLR 4 para reconhecer os elementos do código e verificar a estrutura dos comandos. Em seguida, constrói e exibe a árvore sintática abstrata (AST) e verifica os tipos e o escopo das variáveis. Se encontrar um erro, informa a linha e a coluna. Se a análise terminar sem erros, o interpretador percorre a AST e executa os comandos.
Como executar
Instale o JDK 21. Na primeira compilação, o Maven Wrapper precisa de acesso à internet para baixar o Maven e as dependências.

1. Clone o repositório e entre na pasta do projeto.
git clone https://github.com/augusto-s0uza/projetoCompiladores.git
cd projetoCompiladores/antlr4_java_template-main
Se já tiver o projeto, abra o terminal na pasta antlr4_java_template-main, onde fica o arquivo pom.xml.

2. Compile o projeto com o comando do seu sistema.

No Windows (PowerShell)
.\mvnw.cmd clean package
No Linux ou macOS
sh ./mvnw clean package
3. Execute o exemplo de compra.
java -jar target/compiler.jar -i tests/validos/compra.cx
O terminal exibe a AST e a nota da compra. Nesse exemplo, o desconto reduz o preço de cada suco de R$ 5,00 para R$ 4,00. As três unidades somam R$ 12,00.

Para executar outro programa, troque o caminho após -i. Para abrir também a árvore sintática concreta do ANTLR em uma janela, acrescente -v ao final do comando. Pressione Enter no terminal para encerrar a visualização.
