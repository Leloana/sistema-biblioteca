# Arquitetura do Sistema de Biblioteca

O sistema é uma aplicação desktop em Java 21, usada pelo bibliotecário numa máquina só. Não tem login nem servidor: a interface, as regras e o banco rodam no mesmo processo.

## Visão conceitual

```mermaid
flowchart TD
  B([Bibliotecário]) --> V
  subgraph V [Visão - Swing]
    V1[Janela principal]
    V2[Telas de cadastro]
    V3[Telas de empréstimo e devolução]
  end
  subgraph C [Controle]
    C1[LivroController]
    C2[AlunoController]
    C3[EmprestimoController]
    C4[DevolucaoController]
  end
  subgraph M [Modelo - domínio]
    M1[Aluno, Debito]
    M2[Livro, Titulo]
    M3[Emprestimo, Item]
  end
  subgraph P [Persistência - DAO]
    P1[Interfaces DAO]
    P2[Implementações JPA]
  end
  DB[(SQLite<br/>biblioteca.db)]

  V --> C
  C --> M
  C --> P1
  P2 -. implementa .-> P1
  P2 --> M
  P2 -- Hibernate 6 --> DB
```

A fonte do diagrama em PlantUML fica em [`diagramas/arquitetura.puml`](diagramas/arquitetura.puml).

## Elementos

| Camada | Responsabilidade | Tecnologia |
|---|---|---|
| **Visão** | Telas que o bibliotecário usa: janela principal, cadastro de livros e alunos, empréstimo e devolução. Só mostra dados e repassa as ações ao controle, sem regra de negócio. | Swing |
| **Controle** | Um controlador por caso de uso. Recebe a ação da tela, valida a entrada, pede os objetos ao DAO, chama o modelo e devolve o resultado para a tela. | Java |
| **Modelo** | Classes do domínio, vindas do Codigo2: `Aluno`, `Debito`, `Livro`, `Titulo`, `Emprestimo` e `Item`. É onde ficam as regras, como o cálculo da data de devolução e a verificação de débito. | Java, anotações JPA |
| **Persistência** | Interfaces DAO (`LivroDAO`, `AlunoDAO`, `EmprestimoDAO`...) e as implementações delas com JPA. Isola o resto do sistema do banco. | JPA (Hibernate 6), `hibernate-community-dialects` |
| **Banco** | Arquivo local com as tabelas das entidades. | SQLite |

## Dependências

- A **Visão** depende só do **Controle**.
- O **Controle** depende do **Modelo** e das **interfaces DAO**, nunca das implementações JPA.
- As **implementações JPA** dependem das interfaces DAO, do Modelo (que elas gravam e leem) e do Hibernate.
- O **Modelo** não depende de nenhuma outra camada. As anotações JPA nas entidades são só metadado de mapeamento.

As dependências só descem: nenhuma camada de baixo conhece a de cima. A classe `Main` monta as peças na inicialização: cria os DAOs, passa para os controladores e abre a janela principal.

## Padrões e justificativa

**MVC.** Separa a tela (Swing) da regra de negócio. O mesmo controlador pode ser chamado por outra tela ou por um teste sem abrir janela, e trocar a interface não mexe no modelo. Também casa com o Codigo2, em que a classe `Controle` já faz o papel de controlador do Emprestar Livro.

**Camadas.** Organiza o sistema em Visão, Controle, Modelo e Persistência, com dependência num sentido só. Cada camada pode mudar sem quebrar as de cima, e cada pessoa da dupla consegue trabalhar numa camada sem esbarrar na outra.

**DAO.** O enunciado pede persistência com DAO. O controle conversa com interfaces e não sabe se embaixo tem JPA, SQLite ou uma implementação em memória. Isso permite testar os casos de uso com um DAO falso e trocar o banco sem mexer nas regras.

**Por que não SOA ou microsserviços.** É uma aplicação local, de um usuário, sem integração com outros sistemas. Separar em serviços só traria rede, implantação e falha parcial sem nenhum ganho.

## Decisões

| Tema | Decisão |
|---|---|
| Interface | Swing (Java 21) |
| Banco | SQLite via JPA (Hibernate 6), dialeto do `hibernate-community-dialects` |
| Segurança | Sem login; uso local pelo bibliotecário |
| Build e testes | Maven e JUnit 5 |
| Modelo | Segue o Codigo2: `Livro` conhece o seu `Titulo` e o aluno é identificado pelo RA (`String`) |

As decisões foram fechadas na issue #3.
