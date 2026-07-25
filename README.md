# Sudoku em Java com Swing

Projeto de Sudoku desenvolvido em **Java 17**, com interface gráfica **Swing**, menu interativo, validação de conflitos e números de rascunho.

## Funcionalidades

1. Iniciar um novo jogo;
2. Colocar um número informando linha, coluna e valor;
3. Remover números inseridos pelo jogador;
4. Visualizar e verificar o jogo atual;
5. Consultar status: não iniciado, incompleto ou completo, com ou sem erros;
6. Limpar números e rascunhos do jogador, mantendo os números fixos;
7. Finalizar somente quando o tabuleiro estiver completo e válido;
8. Adicionar ou remover números de rascunho em células vazias.

## Requisitos

- Java 17 ou superior
- Maven 3.8 ou superior

## Executar pelo IntelliJ

1. Abra a pasta como projeto Maven.
2. Aguarde o Maven carregar as dependências.
3. Execute `SudokuApplication.java`.

Sem argumentos, o programa usa automaticamente o tabuleiro da imagem fornecida.

## Informar números iniciais pelos argumentos do `main`

Formato de cada argumento:

```text
linha,coluna=valor
```

Os índices usados nos argumentos vão de **1 a 9**.

Exemplo:

```text
1,1=9 1,2=5 1,3=8 1,8=2
```

No IntelliJ, informe esses valores em:

```text
Run > Edit Configurations > Program arguments
```

## Executar pelo terminal

```bash
mvn clean package
java -jar target/sudoku-java-swing-1.0.0.jar
```

Com argumentos personalizados:

```bash
java -jar target/sudoku-java-swing-1.0.0.jar 1,1=9 1,2=5 1,3=8 1,8=2
```

## Testes

```bash
mvn test
```

## Estrutura

```text
src/main/java/br/com/sudoku
├── app
│   ├── InitialBoardParser.java
│   └── SudokuApplication.java
├── model
│   ├── Board.java
│   ├── Cell.java
│   └── GameStatus.java
├── service
│   └── GameService.java
└── ui
    ├── SudokuCellPanel.java
    └── SudokuFrame.java
```

## Como funciona o rascunho

Selecione uma célula vazia ou use a opção **Rascunho** no menu. Informe linha, coluna e número. O número aparecerá pequeno dentro da célula. Ao repetir a mesma operação, o número é removido do rascunho.
