# Exercícios 2 a 6 da página 197

Respostas sobre o Codigo2, do jeito que ficaram no código. Os diagramas citados estão em [`diagramas/`](diagramas/).

## Exercício 2: GRASP Expert e Creator no Emprestar Livro

Caso de uso da Tabela 9.3 (pág. 189). Cada responsabilidade foi para a classe que tem a informação (Expert) ou que contém o objeto criado (Creator).

| Passo | Responsabilidade | Onde ficou | Padrão | Por quê |
|---|---|---|---|---|
| 3 | Aluno cadastrado | `EmprestimoController.verificarAluno` busca pelo DAO | Controller | Saber se existe é pergunta ao banco, e o modelo não conhece DAO |
| 4 | Aluno sem débito | `Aluno.verificaDebito(debitos)` pergunta a cada `Debito.verificaDebito()` | Expert | O débito sabe se foi pago, e o aluno junta a resposta dos seus débitos |
| 5 | Criar o empréstimo | `Aluno.emprestar(livros, data)` cria `Emprestimo` | Creator | O aluno registra os seus empréstimos |
| 6.1 | Livro pode ser emprestado | `Livro.verificaLivro()` e `Livro.isDisponivel()` | Expert | O livro guarda se é exemplar da biblioteca e se está disponível |
| 6.2, 6.3 | Criar o item e ligar o livro | `Emprestimo.emprestar(livros)` cria um `Item` por livro | Creator | O empréstimo contém os itens |
| 7 | Data de devolução de um livro | `Item.calculaDataDevolucao(data)` usa `Livro.verPrazo()`, que pega o prazo do `Titulo` | Expert | O prazo é do título, e o item conhece o seu livro |
| 7 | Data do empréstimo e regra dos 3 ou mais livros | `Emprestimo.calculaDataDevolucao()` | Expert | Só o empréstimo conhece todos os itens |
| 8 | Gravar | `EmprestimoDAO.salvar` chamado pelo controlador | Controller + DAO | Persistência fica fora do modelo |
| 9 | Imprimir | Comprovante montado na `TelaEmprestimo` a partir do `Emprestimo` devolvido | | É apresentação, então fica na visão |

O diagrama de classes com os métodos é o [`classes-emprestar.png`](diagramas/classes-emprestar.png).

## Exercício 3: Coesão e Acoplamento

O Codigo2 tinha baixa coesão em três lugares, e cada um virou uma mudança:

- **A classe `Controle` fazia tudo**: lia os dados, criava os objetos e imprimia. Agora o `EmprestimoController` só coordena o caso de uso, a tela fica na `TelaEmprestimo` e a gravação nos DAOs.
- **O modelo criava objeto a partir de código** (`Aluno(ra)`, `Livro(codigo)`, `Debito(codigo)`), como se fosse buscar no banco. Esses construtores saíram. Quem busca é o DAO, e o modelo recebe objetos prontos. Assim o modelo não fica acoplado à persistência.
- **Métodos com `print`** no modelo foram trocados por retorno de valor. Quem mostra é a tela.

Classes novas que entraram no modelo:

- `Autor` e `Area`, que o exercício 5a pede. O `Titulo` aponta para os dois.
- Interfaces DAO (`LivroDAO`, `DebitoDAO`, `EmprestimoDAO`, `AutorDAO`, `AreaDAO`) e as implementações JPA. O controlador depende só das interfaces, o que deixa o acoplamento baixo e permite testar com DAO em memória.

Não criamos uma classe `Reserva`. Na nossa versão um livro reservado é tratado como indisponível (ver 6.a abaixo).

## Exercício 4: Devolução

As Figuras 9.20 a 9.22 (o livro cita 9.18 a 9.20, mas as da devolução são essas) resolvem o acoplamento: `Aluno` só delega a `Emprestimo`, que fala com o item, sem violar a Lei de Deméter. O que não fica coeso é deixar no `Aluno` a busca do empréstimo em aberto e o cálculo do atraso, que não são informação dele.

Na nossa divisão:

- **Achar o empréstimo em aberto** é pergunta ao banco: `EmprestimoDAO.buscarEmAbertoPorLivro(codigo)`, já usado no Emprestar para mostrar a data prevista.
- **Dar baixa no item** fica no `Item`, que já tem a `dataPrevista` e a `dataDevolucao`.
- **Calcular o atraso e gerar o `Debito`** fica no `Emprestimo` ou no `Item`, que conhecem as datas (Expert), e o `Debito` é criado por quem detecta o atraso (Creator).
- **Coordenar** fica num controlador próprio, `DevolucaoController`, um por caso de uso.

A descrição completa do caso de uso Devolver Livro (4a) e os diagramas dele (4c) estão na #2, em `docs/devolver-livro.md`.

## Exercício 5: Controlador

- **a) Interface gráfica.** `TelaEmprestimo`: o bibliotecário digita o RA, adiciona os livros pelo código e vê título, autor, área, ISBN e prazo de cada um antes de confirmar. A `TelaLivros` cadastra os livros com autor e área. Autor e área são reaproveitados pelo nome: dois livros do mesmo autor apontam para o mesmo `Autor`.
- **b) Informações dos livros.** O enunciado pede arquivo texto, mas o trabalho final pede banco com DAO, então os livros ficam no SQLite pelo `LivroDAO`.
- **c) Classe controladora.** `EmprestimoController`. Valida o aluno (não cadastrado, em débito), valida cada livro (não cadastrado, exemplar da biblioteca, indisponível) e só então chama `Aluno.emprestar`. Todos os erros voltam como mensagem para a tela.
- **d) Persistir os empréstimos.** No banco, pelo `EmprestimoDAO`. O empréstimo, os itens e o livro marcado como indisponível são gravados numa transação só.

## Exercício 6: Modelo atualizado

O [`classes-emprestar.png`](diagramas/classes-emprestar.png) é a Figura 9.26 com as mudanças: camadas de visão, controle, modelo e persistência, um controlador por caso de uso (`EmprestimoController`, `LivroController`), `Autor` e `Area`, e as interfaces DAO. O [`sequencia-emprestar.png`](diagramas/sequencia-emprestar.png) completa a Figura 11.11 com os passos 8 e 9 e os fluxos alternativos.

## Simplificações

- **6.a Livro reservado:** não há classe `Reserva`. Livro reservado ou emprestado aparece como indisponível, e a tela mostra a data de devolução prevista, como pede o fluxo.
- **Um autor por título:** o livro pode ter vários autores na vida real, mas o exercício só pede a classe, então cada título tem no máximo um autor e uma área.
- **Arquivo texto (5b e 5d):** trocado pelo banco SQLite com DAO, como pede o trabalho final.
