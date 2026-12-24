# Caso de uso Devolver Livro

Descrição do caso de uso no formato da Tabela 9.3 do livro (pág. 189), que descreve o Emprestar Livro. É o item 2.c do enunciado e o exercício 4a da pág. 197.

## Descrição

**Caso de uso:** Devolver Livro

**Ator:** Bibliotecário

**Pré-condição:** o livro foi emprestado pelo caso de uso Emprestar Livro e ainda não foi devolvido.

### Fluxo principal

1. O aluno entrega os livros ao bibliotecário.
2. O bibliotecário informa no sistema o código de cada livro.
3. Para cada livro:
   1. O sistema busca o empréstimo em aberto do livro.
   2. O sistema registra a data de devolução no item do empréstimo.
   3. O sistema marca o livro como disponível.
   4. O sistema calcula os dias de atraso do livro, comparando a data de devolução com a data prevista do item.
4. O sistema calcula o débito do aluno: para cada livro devolvido com atraso, soma os dias de atraso vezes o valor da multa por dia.
5. O sistema grava a devolução: os itens, os livros disponíveis e o débito.
6. O sistema mostra os dados da devolução: aluno, livros, dias de atraso de cada um e o valor do débito.

### Fluxos alternativos

- **(3.a) Livro não cadastrado**
  1. O sistema informa que o livro não está cadastrado.
  2. Retorna ao passo 3 com o próximo livro.
- **(3.b) Livro sem empréstimo em aberto**
  1. O sistema informa que o livro não está emprestado.
  2. Retorna ao passo 3 com o próximo livro.
- **(4.a) Todos os livros devolvidos no prazo**
  1. O sistema não gera débito.
  2. Segue para o passo 5.

**Pós-condição:** os itens devolvidos têm a data de devolução, os livros estão disponíveis para novo empréstimo e, se houve atraso, o aluno tem um débito não pago, que bloqueia novos empréstimos (fluxo 4.a do Emprestar Livro).

### Regras

- **Multa:** R$ 1,00 por dia de atraso, por livro. O livro não fixa o valor; ele diz só que a multa leva em conta quantos livros atrasaram e quantos dias (pág. 63).
- **Um débito por devolução:** os livros atrasados de um mesmo empréstimo, devolvidos juntos, geram um único `Debito` com a soma das multas.
- **Devolução parcial:** o aluno pode devolver só parte dos livros de um empréstimo. O empréstimo continua em aberto para os outros.
- **Dia da devolução:** devolver no dia da data prevista não é atraso.

## Onde cada passo fica no código

Segue a divisão do exercício 4 (ver [`exercicios-emprestar.md`](exercicios-emprestar.md)) e a regra do [`arquitetura.md`](arquitetura.md): o controlador busca e grava, o modelo decide.

| Passo | Responsabilidade | Onde fica | Padrão |
|---|---|---|---|
| 2 a 6 | Coordenar o caso de uso | `DevolucaoController` | Controller |
| 3.1 | Achar o empréstimo em aberto do livro | `EmprestimoDAO.buscarEmAbertoPorLivro(codigo)` | DAO |
| 3.2, 3.3 | Dar baixa no item e liberar o livro | `Emprestimo.devolver(codigoLivro, data)` delega a `Item.devolver(data)` | Expert (Figura 9.22) |
| 3.4 | Dias de atraso | `Item.diasAtraso()` | Expert: o item tem a data prevista e a de devolução |
| 4 | Criar o débito | `Emprestimo.gerarDebito(itens, valorPorDia)` | Creator: o empréstimo conhece o aluno e os itens |
| 5 | Gravar | `EmprestimoDAO.salvar` (itens e livros juntos) e `DebitoDAO.salvar` | DAO |
| 6 | Mostrar | `TelaDevolucao`, com o `Devolucao` (itens e débitos) que o controlador devolve | Visão |

As Figuras 9.21 e 9.22 do livro começam a devolução pelo `Aluno`. Aqui ela começa pelo livro, porque é o que o bibliotecário tem na mão, e o `DevolucaoController` acha o empréstimo pelo DAO. A colaboração do modelo é a da Figura 9.22: o `Emprestimo` fala com o `Item`, sem o aluno mexer nos itens.

A data da devolução entra como parâmetro em `DevolucaoController.devolver(codigos, data)`. A tela passa a data de hoje, e os testes conseguem simular um atraso sem mexer no relógio.

## Diagramas

As fontes em PlantUML ficam ao lado de cada PNG, em [`diagramas/`](diagramas/).

### Casos de uso

![Diagrama de casos de uso](diagramas/casos-de-uso.png)

### Classes, com a camada DAO

![Diagrama de classes do Devolver Livro](diagramas/classes-devolver.png)

### Sequência

![Diagrama de sequência do Devolver Livro](diagramas/sequencia-devolver.png)
