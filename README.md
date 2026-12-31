# Sistema de Biblioteca

[![CI](https://github.com/Leloana/sistema-biblioteca/actions/workflows/ci.yml/badge.svg)](https://github.com/Leloana/sistema-biblioteca/actions/workflows/ci.yml)

Trabalho final da disciplina de Engenharia de Software (UEL, Ciência de Dados e Inteligência Artificial).

Sistema de biblioteca com cadastro de livros e alunos, empréstimo e devolução de livros, persistência com o padrão DAO e fluxo de desenvolvimento com Scrum, Kanban e CI no GitHub.

O código parte do [Codigo2](https://github.com/menolli/EngenhariaDeSoftware/tree/main/Codigo2), do livro *Engenharia de Software Orientada a Objetos: Do Requisito ao Teste*, de André Menolli.

## Tecnologias

| | |
|---|---|
| Linguagem | Java 21 |
| Build | Maven |
| Interface gráfica | Swing |
| Persistência | JPA (Hibernate) com padrão DAO |
| Banco de dados | SQLite |
| Testes | JUnit 5 |
| Arquitetura | MVC + Camadas |

## Funcionalidades

A janela principal tem dois menus, **Cadastros** e **Empréstimos**.

- **Cadastro de livros**: código, título, ISBN, prazo de empréstimo, autor, área e se o livro é exemplar da biblioteca (não sai para empréstimo).
- **Cadastro de alunos**: RA e nome.
- **Emprestar livro**: confere se o aluno está cadastrado e sem débito, recusa livro indisponível ou exemplar da biblioteca e calcula a data de devolução.
- **Devolver livro**: dá baixa nos livros, que voltam a ficar disponíveis, calcula os dias de atraso e gera o débito de R$ 1,00 por dia de atraso por livro.

## Setup

É preciso ter instalado:

- **JDK 21** (por exemplo o [Temurin](https://adoptium.net/))
- **Maven 3.9** ou mais novo

Não precisa instalar banco de dados. O SQLite vem como dependência do Maven, e o arquivo `biblioteca.db` é criado na pasta onde o sistema roda, na primeira execução. As tabelas são criadas e atualizadas pelo Hibernate (`hbm2ddl.auto=update`, em [`persistence.xml`](src/main/resources/META-INF/persistence.xml)). O arquivo fica fora do Git, e para começar com o banco vazio basta apagá-lo.

```bash
git clone https://github.com/Leloana/sistema-biblioteca.git
cd sistema-biblioteca
```

## Execução

```bash
mvn compile exec:java -Dexec.mainClass=src.Main
```

Para usar o sistema, cadastre primeiro alguns livros e alunos no menu **Cadastros**. Depois faça empréstimos e devoluções no menu **Empréstimos**.

## Testes

```bash
mvn verify
```

Roda os testes unitários e de integração com JUnit 5:

- **Testes dos controladores**: usam DAOs em memória e cobrem os fluxos principal e alternativos de cada caso de uso.
- **Testes dos DAOs e de integração**: gravam num banco SQLite temporário, criado e apagado a cada teste, então não mexem no `biblioteca.db`.

O CI ([`ci.yml`](.github/workflows/ci.yml)) roda o mesmo `mvn verify` em todo PR para a `main`, e o PR só entra com o build passando.

## Documentação

| Documento | Conteúdo |
|---|---|
| [`docs/arquitetura.md`](docs/arquitetura.md) | Visão conceitual, elementos e dependências, padrões MVC e Camadas |
| [`docs/exercicios-emprestar.md`](docs/exercicios-emprestar.md) | Exercícios da pág. 197, diagramas de classes e de sequência do Emprestar Livro |
| [`docs/testes-emprestar.md`](docs/testes-emprestar.md) | Casos de teste do Emprestar Livro |
| [`docs/devolver-livro.md`](docs/devolver-livro.md) | Caso de uso Devolver Livro, diagramas de casos de uso, classes e sequência |

Os diagramas ficam em [`docs/diagramas/`](docs/diagramas/), com o fonte PlantUML (`.puml`) e a imagem (`.png`).

## Rastreabilidade

Cada requisito do enunciado aponta para o documento ou diagrama que o atende e para o código e os testes que o implementam.

### Devolver Livro (requisito 2c)

| Requisito | Documento ou diagrama | Código | Testes |
|---|---|---|---|
| Descrever o caso de uso | [`devolver-livro.md`](docs/devolver-livro.md): fluxo principal (passos 1 a 6), fluxos alternativos 3.a, 3.b e 4.a e regras | | |
| Diagrama de casos de uso | [`casos-de-uso.png`](docs/diagramas/casos-de-uso.png) | | |
| Diagrama de classes com DAO | [`classes-devolver.png`](docs/diagramas/classes-devolver.png) | `TelaDevolucao`, `DevolucaoController`, `Devolucao`, `Emprestimo`, `Item`, `Debito`, `LivroDAO`, `EmprestimoDAO`, `DebitoDAO` | |
| Diagrama de sequência | [`sequencia-devolver.png`](docs/diagramas/sequencia-devolver.png) | `DevolucaoController.devolver(codigos, data)` | |
| Passo 3.1: achar o empréstimo em aberto | Sequência, `buscarEmAbertoPorLivro` | `EmprestimoDAO.buscarEmAbertoPorLivro` | `JpaEmprestimoDAOTest` |
| Passos 3.2 e 3.3: baixa do item e livro disponível | Sequência, `devolver` | `Emprestimo.devolver`, `Item.devolver` | `DevolucaoTest` |
| Passo 3.4: dias de atraso | Sequência, `diasAtraso` | `Item.diasAtraso` | `DevolucaoTest` |
| Passo 4: débito de R$ 1,00 por dia por livro | Sequência, `gerarDebito` | `Emprestimo.gerarDebito`, `DevolucaoController.MULTA_POR_DIA` | `DevolucaoTest`, `DevolucaoControllerTest` |
| Passo 5: gravar no banco | Sequência, `salvar` | `EmprestimoDAO.salvar`, `DebitoDAO.salvar` | `DevolucaoControllerJpaTest` |
| Passo 6: mostrar a devolução | Sequência, `TelaDevolucao` | `TelaDevolucao.comprovante` | |
| 3.a livro não cadastrado e 3.b livro não emprestado | Descrição, fluxos alternativos | `DevolucaoController.buscarEmprestimo` | `DevolucaoControllerTest` |
| 4.a devolução sem atraso | Descrição, fluxo alternativo | `Emprestimo.gerarDebito` (sem débito) | `DevolucaoTest`, `DevolucaoControllerTest` |

## Equipe

- [@Leloana](https://github.com/Leloana)
- [@rafatokairin](https://github.com/rafatokairin)

## Licença

O código-base é de André Menolli, sob a [Apache License 2.0](LICENSE). Este repositório mantém a mesma licença.
