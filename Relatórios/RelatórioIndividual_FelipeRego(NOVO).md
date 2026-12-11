# Relatório Individual - Arquiteto De Software

* **Autor:** Felipe Silva Rêgo
* **Matrícula:** 202604043
* **Projeto:** Sistema de RPG por Turnos (Java + ORMLite/SQLite)
* **Papel no Projeto:** Modelagem Arquitetural (UML) e Documentação Técnica

---

## 1. Resumo das Atividades
Minha contribuição no projeto concentrou-se na modelagem UML completa do backend e na elaboração do relatório de funcionamento do sistema. O trabalho consistiu em analisar as classes desenvolvidas no pacote model e traduzir a estrutura, os relacionamentos e os fluxos de execução em seis diagramas PlantUML com atualização em todos e em uma documentação técnica em Markdown.

---

## 2. O que foi entregue? (Principais Commits)

### 2.1. Diagrama de Classes (Diagrama de Classes - RPG)
Modelagem estática de todo o pacote model, contemplando:
* **Hierarquia e Contratos:** Classe abstrata Entidade (com atributos vitais, slots ataque1 a ataque4 e métodos processarEfeitosTurno() e estaAtordoado()), herdada por Player e Monstro, além da interface Inventario implementada por Player;
* **Entidades e Persistência:** Classe Habilidade, gerenciador de conexão Database e camada de repositórios com operações CRUD e cache em memória;
* **Relacionamentos:** Mapeamento explícito de herança, implementação, associações dos repositórios e dependências de combate e persistência entre Player, Monstro, Habilidade, Database e HabilidadeRepository.
* **Alinhamento com o Código:** Inclusão das constantes estáticas QUANTIDADE_MAXIMA_POCOES_HP e QUANTIDADE_MAXIMA_POCOES_STM ({static} e {readOnly}), dos métodos resetarParaNovoJogo e usarHabilidade em Player, e de criarInstanciaParaSpawn e atacar em Monstro.

### 2.2. Diagramas de Casos de Uso
* **Visão do Jogador** (Diagrama de Casos de Uso - RPG): Mapeia o ator Jogador interagindo com Movimentação e Iniciar Batalha, desdobrando o combate em Ataque Simples, Usar Habilidade e Inventário, todos conectados ao caso de uso Salvar Dados;
* **Visão do Monstro** (Diagrama de Casos de Uso - Monstro): Mapeia o ator Monstro executando o caso de uso Executar Turno, que inclui Verificar Atordoamento e Atacar Jogador. O ataque é detalhado em Sortear Ataque, Testar Esquiva e Aplicar Dano e Efeitos, com persistência em Salvar Dados.

### 2.3. Diagramas de Sequência
* Atualização de Todos os Diagramas de Sequência:
* **Turno de Batalha** (Diagrama de Sequência - Turno de Batalha): Descreve o ciclo completo de combate dividido em três blocos: Preparação da Batalha, turno do Jogador, turno do Monstro;
* **Ataque do Monstro** (Diagrama de Sequência - Ataque do Monstro): Detalha especificamente a lógica interna do ataque inimigo em duas etapas: Seleção da Habilidade e Execução do Ataque, documentando a filtragem dos slots válidos, o sorteio aleatório, a rolagem do dado d20 contra agility, a aplicação dos efeitos (burn, poison, stun, lifesteal, stmSteal) e o encerramento da conexão com rpg.db.
* **Exploração** (Diagrama de Sequência - Exploração): Novo diagrama adicionado para documentar o fluxo de exploração do sistema, complementando os cenários de combate.

### 2.4. Documentação Principal do Repositório (README.md)
Criação, estruturação e atualização do arquivo README.md na raiz do projeto, reunindo de forma organizada:
* Apresentação geral do **DG Crawler**, plataforma, público-alvo, tabela de integrantes com cargos/escopo e lista de tecnologias utilizadas.
* Integração visual dos 5 diagramas UML (Classes, Casos de Uso e Sequência) diretamente na página inicial do repositório.
* Síntese da arquitetura do back-end e guia passo a passo de requisitos e execução do front-end (LibGDX e Gradle via IntelliJ IDEA e terminal).
* Registro das referências e inspirações de design do projeto.

### 2.5. Relatório de Funcionamento do Sistema
Redação da documentação técnica em Markdown contendo:
* Visão geral das tecnologias (Java, ORMLite, SQLite).
* Tabela de responsabilidades das classes e interfaces do pacote model.
* Explicação das regras de negócio: validação de atributos via setters, efeitos por turno, mecânicas de inventário/troca de armas e passo a passo do combate.
* Descrição do funcionamento da camada de repositórios (inicialização de tabelas, CRUD e cache em memória).
<img width="1600" height="157" alt="Github1" src="https://github.com/user-attachments/assets/621becd5-b2d9-4282-9a62-dd57a6c75a13" />
<img width="1601" height="321" alt="Github2" src="https://github.com/user-attachments/assets/b62abbb0-70e0-4b45-b5fb-c3b8a6425808" />
<img width="1387" height="140" alt="Commit2" src="https://github.com/user-attachments/assets/a1f6a988-ea43-4879-837a-6c8c5d955995" />

---

## 3. Ferramentas Utilizadas
* **PlantUML:** Elaboração dos 5 diagramas UML (1 de Classes, 2 de Casos de Uso e 2 de Sequência).
* **Markdown:** Redação e formatação do relatório técnico de funcionamento e do relatório individual.
* **Java / ORMLite:** Leitura e análise do código-fonte do backend para garantir consistência entre a implementação e a documentação.

---

## 4. Desafios e Aprendizados
* Garantir que cada método, assinatura e dependência nos diagramas correspondesse exatamente à implementação real do pacote model.
* Equilibrar o detalhamento técnico nos diagramas de sequência, como o uso de notas explicativas para regras de dado 20 e efeitos de status, para manter a leitura limpa sem perder informações essenciais.
* Aprender as regras para estruturação dos UML's
* A modelagem evidenciou pontos de melhoria técnica no projeto, como o acoplamento de Player e Monstro à classe Database durante o combate.
* A estruturação em UML proporcionou maior entendimento do relacionamento entre classes e como cada classe deve se relacionar para desenvolvimento de um código bem estruturado e coeso com a proposta inicial.
* Aprender e aplicar as convenções formais da UML (como {static} e {readOnly} para constantes static final e atributos final).
* A modelagem inicial evidenciou pontos de melhoria técnica no projeto — como o acoplamento de Player e Monstro à classe Database e ao HabilidadeRepository durante o combate e refletido nos novos diagramas.

---

## 5. Conclusão
* É importante mencionar a necessidade de aproximação do programador Back-End com o Arquiteto de Software, visto que é necessario os dois esterem alinhados para uma estruturação correta do código.
* Os diagramas UML e o relatório de funcionamento entregues consolidam a visão arquitetural e comportamental do sistema de RPG, servindo tanto como documentação acadêmica quanto como referência prática para manutenção e evolução do projeto.
