# 🚚 GynLog: Sistema de Controle de Gastos da Frota Veicular

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java_Swing_%2B_FlatLaf-007396?style=for-the-badge)
![NetBeans](https://img.shields.io/badge/IDE-NetBeans-1B6AC6?style=for-the-badge&logo=apachenetbeanside&logoColor=white)
![ADS](https://img.shields.io/badge/ADS-2º_Período-1F6FEB?style=for-the-badge)
![Data](https://img.shields.io/badge/Desenvolvido_em-Nov/Dez_2025-2EA043?style=for-the-badge)

> **Projeto Integrador do 2º período de Análise e Desenvolvimento de Sistemas (ADS) na Faculdade SENAI FATESG.**  
> Desenvolvido entre **novembro e dezembro de 2025**, integrando Programação Orientada a Objetos em Java, Engenharia de Requisitos, Modelagem de Processos de Negócio e Sistemas Operacionais.

---

## 📖 Contexto do Projeto

A empresa fictícia de transporte de cargas **GynLog** precisava de um sistema desktop multiplataforma (compatível com Windows e Linux) para registrar e controlar os gastos financeiros de cada veículo da sua frota, com armazenamento em arquivos texto (`.csv`) compatíveis com planilhas eletrônicas.

A solução foi construída em **Java Swing** com visual moderno utilizando **FlatLaf (Light Theme + fonte Inter)**, arquitetura baseada em **MVC com camada de persistência em CSV** e documentação completa de requisitos, processos de negócio e modelagem UML.

---

## ✅ Funcionalidades Implementadas

- **Autenticação de usuários (`TelaLogin`):** acesso via login e senha validados a partir de uma base inicial de 20 usuários cadastrados (`usuarios.csv`).
- **Dashboard principal (`TelaPrincipal`):** visão resumida da frota e acesso rápido a todos os módulos do sistema.
- **Gestão de veículos (`TelaCadastroVeiculo` e `TelaAlteraçãoVeiculo`):**
  - Cadastro com placa, marca, modelo, ano de fabricação, cor e status (`Ativo` ou `Inativo`);
  - Validação contra placas duplicadas;
  - Consulta, edição de dados e alteração de status;
  - Regra de integridade que impede excluir veículos ou alterar placas que já possuam despesas vinculadas.
- **Categorização e tipos de despesa (`TelaCadastroDespesa`):**
  - 5 categorias principais pré-configuradas (Combustível e Rodagem, Manutenção e Reparos, Documentação e Impostos, Seguro, Desvalorização/Custo de Aquisição);
  - Cadastro, edição e exclusão de tipos de despesa (com `IPVA` e `Multa` já inicializados no sistema);
  - Bloqueio de exclusão de tipos de despesa que já estejam em uso.
- **Lançamento de movimentações (`TelaVincularDespesa`):** vínculo de despesas a veículos cadastrados com data, valor e observação, além de edição e remoção de lançamentos.
- **Relatórios gerenciais e exportação (`TelaDeRelatrios`):**
  - Despesas realizadas por veículo específico;
  - Somatório total de gastos da frota por mês/ano (incluindo visão de combustível);
  - Somatório anual de gastos com IPVA;
  - Listagem de veículos inativos na frota;
  - Relatório anual de multas por veículo;
  - Exportação de relatórios para arquivos `.csv` compatíveis com Excel/planilhas.

---

## 🏗️ Arquitetura e Modelagem

O sistema segue o padrão **Model-View-Controller (MVC)** combinado com uma **camada dedicada de Persistência**:

- **`visao` (View):** 7 janelas Swing (`JFrame`) desenvolvidas no NetBeans com estilização `FlatLaf`.
- **`classes` (Model + Controller):** entidades de domínio (`Veiculo`, `Usuario`, `Movimentacao`, `TipoDespesa`, `CategoriaPrincipal`) e o controlador central `GynLogController`, responsável pelas regras de negócio e coordenação entre telas e arquivos.
- **`persistencia` (Persistence):** interface `IPersistenciaArquivo` e classe `PersistenciaCSV` para leitura e gravação dos arquivos `.csv`.
- **`bancodedados`:** classe `MockBancoDados` para inicialização padrão de usuários quando os arquivos ainda não existem.

### Diagrama de Classes (UML)

![Diagrama de Classes UML do GynLog](./docs/Artefatos_PI/UML_GynLog.png)

> Uma análise técnica detalhada das camadas e dos conceitos de POO aplicados no código também está disponível em [GynLog/README.md](./GynLog/README.md).

---

## 📄 Documentação e Artefatos do Projeto Integrador

Além do software, o projeto reúne os artefatos de engenharia e documentação produzidos pela equipe:

| Artefato | Descrição | Arquivo |
| :--- | :--- | :--- |
| **Proposta do PI 2025/2** | Documento oficial do Projeto Integrador da Faculdade SENAI FATESG com contexto, requisitos, relatórios e critérios de avaliação. | [2_PI2025_2_Geral_ADS_2.pdf](./docs/2_PI2025_2_Geral_ADS_2.pdf) |
| **ERS (Especificação de Requisitos)** | 20 Requisitos Funcionais, 10 Requisitos Não Funcionais, Diagrama de Casos de Uso e Matriz de Rastreabilidade. | [ERS_GynLog.pdf](./docs/Artefatos_PI/ERS_GynLog.pdf) |
| **Processos de Negócio** | Macroprocesso, EPS (Entradas, Processamento e Saídas), Regras Mínimas de Operação, Matriz RACI e Fluxogramas. | [Artefato Processos de Negocios.pdf](./docs/Artefatos_PI/Artefato%20Processos%20de%20Negocios.pdf) |
| **Sistemas Operacionais** | Tabela comparativa técnica de desempenho, segurança e usabilidade entre Linux, Windows, macOS e Unix. | [Artefato Sistemas Operacionais.pdf](./docs/Artefatos_PI/Artefato%20Sistemas%20Operacionais.pdf) |
| **Diagrama UML** | Diagrama de classes completo detalhando pacotes, atributos, métodos e relacionamentos. | [UML_GynLog.png](./docs/Artefatos_PI/UML_GynLog.png) |

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java (JDK 21)
- **Interface Gráfica:** Java Swing + [FlatLaf 3.5.2](https://www.formdev.com/flatlaf/) + FlatLaf Fonts Inter 4.0
- **Persistência:** Arquivos texto estruturados em `.csv`
- **IDE e Build:** Apache NetBeans (estrutura de projeto Ant)

---

## 📂 Estrutura do Repositório

```text
projetoGynLog/
├── README.md                                        # Documentação principal do repositório
├── docs/
│   ├── README.md                                    # Guia dos artefatos de documentação
│   ├── 2_PI2025_2_Geral_ADS_2.pdf                   # Proposta oficial do Projeto Integrador 2025/2
│   └── Artefatos_PI/
│       ├── ERS_GynLog.pdf                           # Especificação de Requisitos de Sistema
│       ├── Artefato Processos de Negocios.pdf       # Modelagem de Processos de Negócio
│       ├── Artefato Sistemas Operacionais.pdf       # Comparativo de Sistemas Operacionais
│       └── UML_GynLog.png                           # Diagrama de Classes UML
└── GynLog/
    ├── README.md                                    # Análise técnica da arquitetura e POO
    ├── build.xml                                    # Script de build gerado pelo NetBeans
    ├── nbproject/                                   # Configurações do projeto NetBeans
    ├── *.csv                                        # Base de dados inicial em CSV
    └── src/
        ├── bancodedados/                            # Carga inicial de usuários (MockBancoDados)
        ├── classes/                                 # Modelos de domínio e GynLogController
        ├── imagens/IconesBotoes/                    # Ícones utilizados na interface gráfica
        ├── libs/                                    # Bibliotecas FlatLaf (.jar)
        ├── persistencia/                            # Interface e implementação de persistência CSV
        └── visao/                                   # Telas Swing (.java e .form)
```

---

## ▶️ Como Executar

### Pré-requisitos

- **JDK 21** (ou superior) instalado.
- **Apache NetBeans** (recomendado para abrir e executar o projeto com a estrutura original).

### Executando pelo Apache NetBeans

1. Clone o repositório:
   ```bash
   git clone https://github.com/Guiba2077/projetoGynLog.git
   ```
2. No **NetBeans**, abra o projeto localizado na subpasta `GynLog/`.
3. Execute a classe principal `visao.TelaLogin` (`Shift + F6` / *Run File*).

### Acesso padrão para testes

O sistema já vem com usuários cadastrados em `GynLog/usuarios.csv`. Para entrar rapidamente:

- **Usuário:** `user1` (disponível de `user1` até `user20`)
- **Senha:** `123`

---

## 👥 Integrantes

Projeto desenvolvido em equipe no 2º período de **Análise e Desenvolvimento de Sistemas (ADS)** (Novembro/Dezembro de 2025):

- **Guilherme Silva Costa** ([GitHub @Guiba2077](https://github.com/Guiba2077))
- **Lucio Aguiar de Souza**
- **Luiz Henrique Alves Ferreira**
