# Arquitetura do Sistema de Biblioteca

O sistema é uma aplicação desktop em Java 21, usada pelo bibliotecário numa máquina só. Não tem login nem servidor: a interface, as regras e o banco rodam no mesmo processo.

## Visão conceitual

![Visão conceitual da arquitetura](diagramas/arquitetura.png)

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

- A **Visão** chama só o **Controle** e lê os objetos do **Modelo** que ele devolve. Não acessa a persistência.
- O **Controle** depende do **Modelo** e das **interfaces DAO**, nunca das implementações JPA.
- As **implementações JPA** dependem das interfaces DAO, do Modelo (que elas gravam e leem) e do Hibernate.
- O **Modelo** não depende de nenhuma outra camada. As anotações JPA nas entidades são só metadado de mapeamento.

As dependências só descem: nenhuma camada de baixo conhece a de cima. A classe `Main` monta as peças na inicialização: cria os DAOs, passa para os controladores e abre a janela principal.

## Padrões e justificativa

**MVC.** Separa a tela (Swing) da regra de negócio. O mesmo controlador pode ser chamado por outra tela ou por um teste sem abrir janela, e trocar a interface não mexe no modelo. Também casa com o Codigo2, em que a classe `Controle` já faz o papel de controlador do Emprestar Livro. No nosso código ela passa a se chamar `EmprestimoController`, o mesmo nome usado nos diagramas.

**Camadas.** Organiza o sistema em Visão, Controle, Modelo e Persistência, com dependência num sentido só. Cada camada pode mudar sem quebrar as de cima, e cada pessoa da dupla consegue trabalhar numa camada sem esbarrar na outra.

**DAO.** O enunciado pede persistência com DAO. O controle conversa com interfaces e não sabe se embaixo tem JPA, SQLite ou uma implementação em memória. Isso permite testar os casos de uso com um DAO falso e trocar o banco sem mexer nas regras.

**Por que não SOA ou microsserviços.** É uma aplicação local, de um usuário, sem integração com outros sistemas. Separar em serviços só traria rede, implantação e falha parcial sem nenhum ganho.

## Regras com estado persistente

O Codigo2 decide algumas regras com valores fixos no próprio modelo, como `Aluno.verificaDebito()`, que cria um `Debito` na hora. Com o banco, a regra passa a depender do que está gravado, e fica assim:

- O **Modelo não acessa o DAO.** Quem busca os dados é o controlador.
- No Emprestar, o `EmprestimoController` busca pelo DAO os débitos **não pagos** do aluno (campo `pago` do `Debito`) e passa para o modelo decidir se o aluno pode pegar livro.
- O mesmo vale para o livro: o controlador busca o `Livro` pelo DAO, e o modelo usa `exemplarBiblioteca` e `disponivel` para decidir se ele pode ser emprestado.
- No Devolver, o `DevolucaoController` busca o empréstimo em aberto, o modelo dá baixa nos itens e calcula o atraso, e o controlador grava o resultado (itens, `Livro.disponivel` e o `Debito` gerado) pelo DAO.

Assim o modelo continua testável sem banco: o teste monta os objetos e chama a regra direto.

## Decisões

| Tema | Decisão |
|---|---|
| Interface | Swing (Java 21) |
| Banco | SQLite via JPA (Hibernate 6), dialeto do `hibernate-community-dialects` |
| Segurança | Sem login; uso local pelo bibliotecário |
| Build e testes | Maven e JUnit 5 |
| Modelo | Segue o Codigo2: `Livro` conhece o seu `Titulo` e o aluno é identificado pelo RA (`String`) |

As decisões foram fechadas na issue #3.
