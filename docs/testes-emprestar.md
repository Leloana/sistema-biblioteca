# Testes do Emprestar Livro

Casos de teste do caso de uso Emprestar Livro (item 4 do enunciado). Cada linha é um teste JUnit em [`EmprestimoControllerTest`](../src/test/java/src/controle/EmprestimoControllerTest.java), que roda no CI a cada PR.

Os testes usam DAOs em memória, então não dependem do banco. O cadastro de partida é:

- aluno Ana, RA 123;
- livros 1 a 4 com prazo de 7 dias;
- livro 5 com prazo de 14 dias;
- livro 9 exemplar da biblioteca.

| Caso | Entrada | Resultado esperado | Teste |
|---|---|---|---|
| CT01 | RA 123, livros 1 e 2 | Empréstimo gravado com 2 itens e os livros ficam indisponíveis | `emprestaParaAlunoSemDebito` |
| CT02 | RA 999 (aluno inexistente) | "O aluno 999 não está cadastrado." e nada é gravado | `recusaAlunoNaoCadastrado` |
| CT03 | RA vazio ou só espaços | "Informe o RA do aluno." | `recusaRaEmBranco` |
| CT04 | RA 123 com um débito não pago | "O aluno 123 está em débito." e nada é gravado | `recusaAlunoComDebito` |
| CT05 | RA 123 com um débito já pago | Aluno liberado para emprestar | `debitoPagoNaoImpedeOEmprestimo` |
| CT06 | RA 123, débito não pago de outro aluno | Aluno liberado para emprestar | `debitoDeOutroAlunoNaoImpedeOEmprestimo` |
| CT07 | Livros 1 e 9 (exemplar da biblioteca) | "O livro 9 é exemplar da biblioteca e não pode ser emprestado." e nada é gravado | `recusaExemplarDaBiblioteca` |
| CT08 | Livro 99 | "O livro 99 não está cadastrado." | `recusaLivroNaoCadastrado` |
| CT09 | Código vazio, "abc" ou "1.5" | "Informe o código do livro, um número inteiro." | `recusaCodigoInvalido` |
| CT10 | Livro 1 já emprestado | "O livro 1 não está disponível. Devolução prevista para dd/mm/aaaa." | `recusaLivroEmprestadoInformandoADevolucao` |
| CT11 | RA 123, nenhum livro | "Adicione pelo menos um livro." | `recusaListaVazia` |
| CT12 | Livros 1, 2 e 1 | "O livro 1 está repetido." e nada é gravado | `recusaLivroRepetido` |

## Data de devolução

Vale o maior prazo entre os livros e, acima de dois livros, mais 2 dias por livro. Todos os itens recebem a mesma data. O teste é `calculaADataDeDevolucao`, com um caso por linha.

| Caso | Livros | Dias a partir do empréstimo |
|---|---|---|
| CT13 | 1 | 7 |
| CT14 | 1 e 2 | 7 |
| CT15 | 1, 2 e 3 (mais de 2 livros) | 9 |
| CT16 | 1, 2, 3 e 4 (mais de 2 livros) | 11 |
| CT17 | 1 e 5 (prazos diferentes) | 14 |
| CT18 | 1, 2 e 5 (mais de 2 livros, prazos diferentes) | 16 |
