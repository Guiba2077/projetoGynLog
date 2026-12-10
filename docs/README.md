# 📚 Documentação do Projeto GynLog

Esta pasta reúne os artefatos de documentação e modelagem produzidos pela equipe durante o **Projeto Integrador do 2º período de Análise e Desenvolvimento de Sistemas (ADS)** na Faculdade SENAI FATESG (Novembro/Dezembro de 2025).

Para a visão geral do projeto, instruções de execução e detalhes do código-fonte, consulte o [README principal](../README.md) ou a [análise técnica da arquitetura](../GynLog/README.md).

---

## 📋 Documento Geral do Projeto Integrador

### Proposta do Projeto Integrador 2025/2 (2º Período - ADS)
- **Arquivo:** [2_PI2025_2_Geral_ADS_2.pdf](./2_PI2025_2_Geral_ADS_2.pdf)
- **Conteúdo:** Documento oficial da Faculdade SENAI FATESG que define o escopo do Projeto Integrador 2025/2 com o tema **Controle de gastos da frota veicular**. Apresenta as competências associadas, o contexto da empresa GynLog, os controles e relatórios solicitados, os dados a serem armazenados, as orientações de entrega por disciplina, os critérios de avaliação e o cronograma do projeto (24/11/2025 a 07/12/2025).

---

## 📂 Artefatos em `Artefatos_PI/`

### 1. Especificação de Requisitos de Sistema (ERS)
- **Arquivo:** [ERS_GynLog.pdf](./Artefatos_PI/ERS_GynLog.pdf)
- **Conteúdo:** Documento formal de Engenharia de Requisitos contendo os **20 Requisitos Funcionais (RF001 a RF020)**, os **10 Requisitos Não Funcionais (RNF001 a RNF010)**, o **Diagrama de Casos de Uso** e a **Matriz de Rastreabilidade** relacionando cada requisito aos respectivos casos de uso do sistema.

### 2. Documento de Processos de Negócio
- **Arquivo:** [Artefato Processos de Negocios.pdf](./Artefatos_PI/Artefato%20Processos%20de%20Negocios.pdf)
- **Conteúdo:** Mapeamento completo da operação da GynLog com foco na **Gestão de Custos e Controle da Frota Veicular**, dividido em:
  - **Macroprocesso, processos e subprocessos:** Gestão de Cadastros, Registro de Gastos e Movimentações, e Relatórios e Decisões;
  - **EPS (Entradas, Processamento e Saídas)** para manutenção de veículos, tipos de despesa, lançamentos e emissão de relatórios;
  - **Regras Mínimas de Operação** garantindo integridade do histórico financeiro;
  - **Matriz RACI** definindo responsabilidades entre Motorista, Analista de Frota, Gestor Administrativo e o Sistema GynLog;
  - **Fluxogramas detalhados** de autenticação, cadastro e gestão de veículos, gestão e vínculo de despesas e geração de relatórios.

### 3. Comparativo de Sistemas Operacionais
- **Arquivo:** [Artefato Sistemas Operacionais.pdf](./Artefatos_PI/Artefato%20Sistemas%20Operacionais.pdf)
- **Conteúdo:** Análise comparativa entre **Linux, Windows, macOS e Unix**, avaliando desenvolvedor, modelo de código-fonte, licença, interface gráfica, linha de comando, núcleo (kernel), suporte a hardware, segurança, estabilidade, desempenho e adoção no mercado. O estudo apoia o requisito multiplataforma (Windows e Linux) do ambiente da GynLog.

### 4. Diagrama de Classes UML
- **Arquivo:** [UML_GynLog.png](./Artefatos_PI/UML_GynLog.png)
- **Conteúdo:** Modelagem orientada a objetos das classes do sistema, apresentando os pacotes `visao`, `controller`, `classes`, `persistencia` e `bancodedados`, com seus respectivos atributos, métodos e relacionamentos.

---

## 👥 Equipe Responsável

- **Guilherme Silva Costa** ([GitHub @Guiba2077](https://github.com/Guiba2077))
- **Lucio Aguiar de Souza**
- **Luiz Henrique Alves Ferreira**
