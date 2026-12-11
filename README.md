# DG Crawler — Projeto-POO

Jogo de **RPG de Fantasia Medieval 2D** (*dungeon crawler*) em perspectiva *top-down* para **Desktop**, com combate estratégico por turnos, desenvolvido em **Java** com **LibGDX**, **ORMLite** e **SQLite**.

---

## Sobre o Projeto

O **DG Crawler** é um jogo *Role-Playing Game* em duas dimensões ambientado em um mundo de fantasia medieval. O jogador controla um personagem, explora masmorras, gerencia itens e habilidades, enfrenta inimigos em combates por turnos e progride ao longo da jornada.

* **Plataforma:** Desktop (Windows, Linux)
* **Público-Alvo:** Entusiastas de fantasia medieval e de jogos de RPG com combate estratégico por turnos.

---

## Integrantes da Equipe

| Aluno | Cargo Atribuído | Escopo de Atuação |
| :--- | :--- | :--- |
| Jhonathan de Oliveira Silva | Líder de Projeto & Técnico | Gerenciamento do projeto e liderança técnica. |
| Felipe Silva Rêgo | Arquiteto de Software | Modelagem arquitetural e estrutura do sistema. |
| Felipe Veloso | Engenheiro de QA / Testes | Garantia de qualidade, validação e testes. |
| João Martins Matos | Desenvolvedor Frontend | Interface gráfica e componentes visuais. |
| Wictor Hugo Damasceno de Oliveira | Desenvolvedor Backend | Regras de negócio e manipulação de dados. |

---

## Tecnologias Utilizadas

* **Linguagem:** Java (Orientado a Objetos)
* **Front-end / Engine 2D:** LibGDX 
* **Build e Dependências:** Gradle
* **Persistência (Back-end):** ORMLite + SQLite
* **Modelagem:** PlantUML (Diagramas de Classes, Casos de Uso e Sequência)

---

## Modelagem UML

### 1. Diagrama de Classes

**Versão Atualizada**

<img width="3462" height="1945" alt="UMLClassesNovo" src="https://github.com/user-attachments/assets/f13ad395-a97b-4282-971f-acdabe9babbd" />

<details>
  <summary>Ver versão anterior (Modelagem Inicial)</summary>
  <br>
  <img width="3447" height="1316" alt="UMLClasses" src="https://github.com/user-attachments/assets/6bf1d5e6-d6ab-4b8c-ad9e-b00b2e85f9d7" />
</details>

---

### 2. Diagramas de Sequência

**Versão Atualizada**

* **Turno de Batalha**
  <br>
  <img width="1172" height="1018" alt="UMLTurnoDeBatalhaNovo" src="https://github.com/user-attachments/assets/fbbebc38-8095-4918-a63f-3d59b547657c" />

* **Ataque do Monstro**
  <br>
  <img width="686" height="514" alt="UMLAtaqueMonstroNovo" src="https://github.com/user-attachments/assets/aa80960d-afb4-413e-915d-c84eaa1393d9" />

* **Exploração**
  <br>
  <img width="1133" height="780" alt="UMLSequenciaExploracao" src="https://github.com/user-attachments/assets/76af5a05-8ca4-4c52-b27f-5d30980deed5" />

<details>
  <summary>Ver versões anteriores (Modelagem Inicial)</summary>
  <br>
  <p><strong>Sequência - Player (Antigo)</strong></p>
  <img width="1172" height="1018" alt="UMLSequenciaPlayer" src="https://github.com/user-attachments/assets/a7052bb2-834a-42b1-96bd-cda64d73c9bb" />
  <br><br>
  <p><strong>Sequência - Monstro (Antigo)</strong></p>
  <img width="596" height="549" alt="UMLSequenciaMonstro" src="https://github.com/user-attachments/assets/587d672b-426a-4b06-b0ad-570c44c62bfa" />
</details>

---

### 3. Diagramas de Casos de Uso

* **Jogador (Player)**
  <br>
  <img width="882" height="532" alt="UMLCasosdeUsoPlayer" src="https://github.com/user-attachments/assets/0ab2ed23-b893-49c2-b3aa-57c511f7635f" />

* **Monstro**
  <br>
  <img width="972" height="396" alt="UMLCasosdeUsoMonstro" src="https://github.com/user-attachments/assets/809e01fd-8341-4e52-ab2e-1bcffcd668e1" />

---

## Arquitetura do Back-end

O pacote 'model' concentra as regras de domínio e persistência de dados:

* **Entidades e Contratos:** 'Entidade' (classe abstrata base), 'Player' (implementa 'Inventario'), 'Monstro' e 'Habilidade'.
* **Persistência:** 'Database' e repositórios ('PlayerRepository', 'MonstroRepository', 'HabilidadeRepository') responsáveis pelo CRUD e cache em memória no SQLite.
* **Combate por Turnos:** Controle de estamina, rolagem de d20 contra agilidade para esquiva, multiplicador de fraqueza elemental/tipo e efeitos por turno.

---

## Execução do Projeto — Front-end

O projeto **DG Crawler** utiliza **Java** e **LibGDX** para o desenvolvimento de um jogo RPG de exploração de masmorras em perspectiva 2D *top-down*.

Atualmente, o front-end contempla a estrutura inicial do jogo, incluindo a tela de exploração, carregamento do mapa, movimentação do jogador e sistema de câmera, além das funcionalidades de interface já implementadas.

### Requisitos

* Java JDK compatível com a versão configurada no projeto.
* IntelliJ IDEA ou outra IDE com suporte a projetos Gradle.
* Conexão com a internet na primeira execução, para baixar as dependências necessárias.

### Como executar

1. Clone o repositório do **DG Crawler**.
2. Abra a pasta raiz do projeto na **IntelliJ IDEA** ou **VSCode**.
3. Aguarde a sincronização e a importação das dependências do Gradle.
4. Na janela **Gradle**, acesse `lwjgl3` → `Tasks` → `application`.
5. Execute a tarefa `run`.

Alternativamente, na raiz do projeto, execute pelo terminal:

**Windows:**
```bat
gradlew.bat lwjgl3:run
```

**Linux/macOS:**
```bash
./gradlew lwjgl3:run
```

### Compatibilidade gráfica (ANGLE)

Em computadores que apresentarem problemas de compatibilidade com OpenGL durante a inicialização do jogo, é possível tentar utilizar o ANGLE como alternativa.

Para isso, são necessárias duas alterações:

1. No arquivo `lwjgl3/src/main/java/com/dgcrawler/lwjgl3/Lwjgl3Launcher.java`, localize a seguinte linha:

```java
// configuration.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.ANGLE_GLES20, 0, 0);
```

Remova os caracteres `//` do início da linha:

```java
configuration.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.ANGLE_GLES20, 0, 0);
```

2. No arquivo `lwjgl3/build.gradle`, localize a seguinte dependência:

```gradle
// implementation "com.badlogicgames.gdx:gdx-lwjgl3-angle:$gdxVersion"
```

Remova os caracteres `//` do início da linha:

```gradle
implementation "com.badlogicgames.gdx:gdx-lwjgl3-angle:$gdxVersion"
```

Salve os dois arquivos e execute novamente o projeto pelo terminal:

```powershell
.\gradlew.bat lwjgl3:run
```

Essa alternativa utiliza o ANGLE para tentar contornar limitações de compatibilidade com OpenGL de determinados drivers gráficos. A execução depende da compatibilidade do hardware e do ambiente.

Após a execução, será aberta a janela do jogo, permitindo visualizar e testar as funcionalidades do front-end atualmente implementadas.

---

## Evidências Visuais

Capturas de tela do **DG Crawler** em execução no desktop (LibGDX), demonstrando exploração de masmorras, combate por turnos e controle de estado do jogo.

### Tela Inicial
<p align="center">
  <img width="850" alt="Tela Inicial" src="https://github.com/user-attachments/assets/f16ca96c-b97c-4b4e-ac15-238fdadce34c" />
</p>

### Exploração de Masmorras
| Mapa 1 — Exploração | Mapa 2 — Progressão |
| :---: | :---: |
| <img alt="Mapa 1" src="https://github.com/user-attachments/assets/95216593-6063-434e-b682-16a323bd8a06" /> | <img alt="Mapa 2" src="https://github.com/user-attachments/assets/bc0c439d-2267-4278-ad00-670d9352b02b" /> |

### Combate Estratégico por Turnos
| Combate 1 — Encontro | Combate 2 — Ações e Habilidades |
| :---: | :---: |
| <img alt="Combate 1" src="https://github.com/user-attachments/assets/8dff5247-ff81-4ecd-810b-824b7b32a908" /> | <img alt="Combate 2" src="https://github.com/user-attachments/assets/bf29ef22-dc28-4ea3-a4e1-746ff3d310c0" /> |

### Interface e Fluxo de Jogo
| Menu de Pausa | Tela de Derrota (Game Over) |
| :---: | :---: |
| <img alt="Menu de Pausa" src="https://github.com/user-attachments/assets/b34b91d1-a34e-4093-bfba-e8bb93b31da8" /> | <img alt="Tela de Morte" src="https://github.com/user-attachments/assets/cb765153-8af4-448f-8001-5574f220e81d" /> |

---

## Referências e Inspirações

* **Franquia Persona (Atlus):** Referência principal para o sistema de combate tático por turnos e navegação dos menus de habilidades/magias da party.
* **Terraria (Re-Logic):** Inspiração para a estética visual 2D em *pixel art* e exploração do ambiente.
* **Stardew Valley (ConcernedApe):** Referência de interface de usuário (UI) e organização intuitiva do sistema de inventário e equipamentos.
* **The Binding of Isaac: Rebirth (Nicalis):** Referência para a diversidade e gerenciamento do catálogo de criaturas (bestiário) e status de combate.
