# **Documentação e Análise do Sistema GynLog**

Este documento detalha a arquitetura, os conceitos de design e a lógica operacional do sistema GynLog, projetado para gestão de frotas. A análise servirá como um guia de estudo para a compreensão do projeto.

---

### 1. Visão Geral e Arquitetura

O GynLog é uma aplicação de desktop Java, construída com a biblioteca gráfica **Swing**, para gerenciar veículos, despesas e usuários de uma frota.

A arquitetura do sistema é fortemente baseada no padrão de projeto **Model-View-Controller (MVC)**. Este padrão é fundamental para organizar o código, separando as responsabilidades em três camadas distintas:

*   **Model (Modelo):** Representa os dados e a lógica de negócio do sistema.
*   **View (Visão):** É a interface gráfica com o usuário (GUI), responsável por exibir os dados e capturar as interações.
*   **Controller (Controlador):** Atua como um intermediário, orquestrando o fluxo de dados entre o Modelo e a Visão.

Além do MVC, o sistema possui uma quarta camada dedicada:

*   **Persistence (Persistência):** Responsável por salvar e carregar os dados do sistema em arquivos, garantindo que as informações não sejam perdidas quando a aplicação é fechada.

---

### 2. Análise Detalhada das Camadas

#### a. Camada de Modelo (Pacote `classes`)

Esta camada contém as classes que representam as entidades do mundo real com as quais o sistema trabalha. Elas são "POJOs" (Plain Old Java Objects), focadas em armazenar dados e, ocasionalmente, conter regras de negócio simples.

*   **`Veiculo.java`:** Representa um veículo da frota.
    *   **Atributos:** `id`, `placa`, `marca`, `modelo`, `cor`, `anoFabricacao`, `ativo`.
    *   **Estrutura:** É uma classe de dados pura, utilizando o conceito de **Encapsulamento**, com atributos privados e métodos públicos `getters` e `setters` para acessá-los. O método `toString()` foi sobrescrito para retornar a placa, facilitando sua exibição em componentes de UI como `JComboBox`.

*   **`Usuario.java`:** Representa um usuário do sistema. Contém `login` e `senha`.

*   **`Movimentacao.java`:** Representa uma despesa associada a um veículo. Contém `id`, `data`, `valor`, `observacao`, e mantém referência a um objeto `Veiculo` e `TipoDespesa`, demonstrando a **associação entre objetos**.

*   **`CategoriaPrincipal.java` e `TipoDespesa.java`:** Estruturam a classificação das despesas. Uma `CategoriaPrincipal` (ex: "Combustível") pode ter vários `TipoDespesa` (ex: "Gasolina", "Etanol").

#### b. Camada de Visão (Pacote `visao`)

Esta camada é responsável por toda a interação com o usuário. As classes neste pacote são `JFrame` (janelas) construídas usando o editor visual do NetBeans.

*   **`TelaLogin.java`:** É o ponto de entrada da aplicação.
    *   **Lógica:** Possui campos de texto para login e senha. Ao clicar no botão "Login", o método `realizarLogin()` é chamado.
    *   **Interação com o Controlador:** Este método **não contém a lógica de validação**. Em vez disso, ele captura os dados da tela e os repassa para o `controller.realizarLogin(login, senha)`. A tela então reage com base no retorno `true` ou `false` do controlador. Isso demonstra a separação de responsabilidades.

*   **`TelaPrincipal.java`:** O dashboard principal após o login.
    *   **Lógica:** Exibe dados resumidos (total de veículos, etc.) e uma tabela. Os botões de funcionalidade (ex: "Gerenciar Veículos") abrem outras telas.
    *   **Interação com o Controlador:** No construtor e no método `atualizarDados()`, a tela solicita os dados mais recentes ao controlador (ex: `controller.getVeiculos()`, `controller.getMovimentacoes()`). Quando uma ação é executada (ex: abrir a tela de cadastro), ela passa a instância do controlador para a nova tela, mantendo um estado único de controle.

#### c. Camada de Controle (Classe `GynLogController`)

Esta é a classe mais importante do sistema, o "cérebro" da aplicação.

*   **Estrutura:**
    *   Ela possui listas (`List<Veiculo>`, `List<Usuario>`, etc.) que funcionam como um cache de dados em memória.
    *   No construtor, ela imediatamente lida com a camada de persistência: verifica se os arquivos `.csv` existem. Se não, cria dados iniciais (`inicializarDadosPadrao`); se sim, carrega os dados dos arquivos (`carregarTodosOsDados`).
    *   Possui uma instância única de `PersistenciaCSV`, que é usada para todas as operações de arquivo.

*   **Métodos Principais:**
    *   **`cadastrarVeiculo(Veiculo v)`:** Recebe um objeto `Veiculo` da tela de cadastro. Antes de adicioná-lo à lista, ela aplica a regra de negócio de não permitir placas duplicadas (`findVeiculoByPlaca`). Se a regra for satisfeita, o veículo é adicionado à lista em memória e, em seguida, o controlador chama `persistencia.salvarVeiculos()` para atualizar o arquivo `.csv`.
    *   **`realizarLogin(String user, String pass)`:** Recebe os dados da `TelaLogin`, percorre a lista de usuários em memória e valida as credenciais. Retorna um booleano simples para a tela.
    *   **`excluirVeiculoSeNaoTiverDespesas(String placa)`:** Exemplo perfeito da lógica de negócio no controlador. Ele verifica em outra lista (`movimentacoes`) se existe alguma despesa para o veículo antes de permitir a exclusão, aplicando a restrição RNF008.

#### d. Camada de Persistência (Pacote `persistencia`)

Responsável por abstrair a forma como os dados são salvos.

*   **`IPersistenciaArquivo.java` (Interface):** Esta interface é um excelente exemplo do conceito de **Abstração**. Ela define um contrato (`salvarDados`, `carregarDados`) mas não se importa com *como* isso será feito. O controlador poderia usar qualquer classe que implemente essa interface. *Observação: No código atual, a `PersistenciaCSV` não implementa formalmente esta interface, mas segue o mesmo princípio de design.*

*   **`PersistenciaCSV.java`:** Implementação concreta que sabe como ler e escrever os objetos do modelo em formato de valores separados por vírgula (CSV).
    *   **`salvarVeiculos(List<Veiculo> veiculos)`:** Percorre a lista de veículos e escreve cada objeto como uma linha em `veiculos.csv`.
    *   **`carregarVeiculos()`:** Lê cada linha de `veiculos.csv`, quebra a linha pela vírgula (split), e constrói um novo objeto `Veiculo` para cada linha lida, retornando a lista completa.

---

### 3. Conceitos de Programação Orientada a Objetos (POO) e Design

O sistema GynLog aplica diversos conceitos fundamentais de POO:

*   **Encapsulamento:** Protege o estado interno dos objetos. As classes do modelo (`Veiculo`, `Usuario`) têm atributos `private` e expõem o acesso através de métodos `public` (`getters` e `setters`). Isso evita que as telas (Visão) modifiquem os dados diretamente, forçando-as a passar pelo Controlador.

*   **Abstração:** O uso de uma camada de persistência separada é uma forma de abstração. O `GynLogController` não precisa saber os detalhes de como um arquivo é escrito no disco; ele apenas chama um método como `persistencia.salvarVeiculos()`. A interface `IPersistenciaArquivo` formaliza essa abstração, permitindo que a implementação concreta (CSV, JSON, banco de dados) seja trocada no futuro sem alterar o controlador (**baixo acoplamento**).

*   **Herança:** É utilizada principalmente pelo framework Swing. Todas as classes da camada de Visão, como `TelaLogin`, usam `extends javax.swing.JFrame`. Isso significa que elas **herdam** todo o comportamento e os atributos de uma janela padrão do Java, e apenas adicionam os componentes específicos (botões, campos de texto).

*   **Polimorfismo:** Embora não haja um exemplo complexo no código, o princípio está presente. Se a `IPersistenciaArquivo` fosse formalmente utilizada, o controlador poderia ter uma variável `IPersistenciaArquivo persistencia` que poderia receber um `new PersistenciaCSV()` ou `new PersistenciaJSON()`, e a chamada `persistencia.salvarDados()` se comportaria de maneira diferente dependendo do objeto real (polimorfismo).

---

### 4. Fluxo de Execução Típico (Exemplo: Login)

1.  **Inicialização:** O método `main` em `TelaLogin.java` é executado.
2.  **Criação do Controlador:** Um único objeto `GynLogController` é instanciado.
3.  **Carga de Dados:** O construtor do controlador é executado, e todos os dados dos arquivos `.csv` são carregados para as listas em memória.
4.  **Criação da Visão:** Uma `TelaLogin` é criada, recebendo a instância do controlador em seu construtor. A tela é exibida.
5.  **Interação do Usuário:** O usuário digita "user1" e "123" e clica no botão "Login".
6.  **Ação na Visão:** O `ActionListener` do botão chama o método `realizarLogin()` dentro de `TelaLogin.java`.
7.  **Delegação para o Controlador:** O método `realizarLogin()` da tela **chama** `controller.realizarLogin("user1", "123")`.
8.  **Processamento no Controlador:** O controlador itera sobre sua `List<Usuario>` e encontra uma correspondência. Ele retorna `true`.
9.  **Atualização da Visão:** A `TelaLogin` recebe `true`, fecha a si mesma (`this.dispose()`) e cria e exibe a `TelaPrincipal`, passando a mesma instância do controlador para ela.

Este fluxo demonstra claramente o padrão MVC: a Visão captura a entrada, o Controlador processa a requisição usando os dados do Modelo e, em seguida, decide qual Visão exibir a seguir.
