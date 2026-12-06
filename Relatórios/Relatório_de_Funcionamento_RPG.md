# Relatório de Funcionamento - RPG

## 1. Visão Geral e Tecnologias
O backend do projeto implementa a lógica de domínio e a persistência de dados de um jogo de RPG por turnos. O sistema gerencia personagens jogáveis, monstros, habilidades, status do personagem, inventário e mecânicas de combate.

* **Linguagem:** Java (Orientado a Objetos)
* **Persistência:** ORMLite integrado a um banco de dados SQLite ('rpg.db')
* **Estrutura:** Organizada no pacote 'model', apresentando interfaces e classes de acesso a dados (padrão *Repository*)

---

## 2. Arquitetura e Estrutura de Classes

| Classe / Interface | Tipo | Responsabilidade Principal |
| :--- | :--- | :--- |
| Entidade | Classe Abstrata | Base comum para combatentes. Define atributos vitais ('hp', 'stm', 'agility', 'str'), slots de ataque ('ataque1' a 'ataque4') e lógica de efeitos por turno. |
| Player | Entidade ('player') | Estende 'Entidade' e implementa 'Inventario'. Representa o jogador, gerencia poções, troca de armas e execução de ataques direcionados. |
| Monstro | Entidade ('monstro') | Estende 'Entidade'. Representa inimigos com nome, fraqueza elemental/tipo e lógica de ataque automatizado (sorteio de habilidades). |
| Habilidade | Entidade | Modela os ataques e magias do jogo (dano, custo de estamina, tipo e flags de efeitos especiais). |
| Inventario | Interface | Define o contrato de ações de inventário ('potionHp', 'potionStm', 'trocarArma'). |
| PlayerRepository | Repositório | Gerencia operações CRUD e cache em memória para registros da tabela 'player'. |
| MonstroRepository | Repositório | Gerencia operações CRUD e cache em memória para registros da tabela 'monstro'. |
| HabilidadeRepository | Repositório | Gerencia operações CRUD e cache em memória para registros de 'Habilidade'. |

---

## 3. Funcionamento do Código

### 3.1. Atributos e Validação (Entidade)
A classe Entidade garante a integridade dos atributos diretamente nos métodos *setters*:
* hp e stm são limitados entre '0' e seus respectivos máximos ('hpMax' e 'stmMax') usando 'Math.max' e 'Math.min'.
* Caso 'hpMax' ou 'stmMax' sejam reduzidos abaixo do valor atual, o valor atual é ajustado automaticamente para não ultrapassar o novo teto.
* 'agility', 'str' e contadores de turnos de status ('turnosBurn', 'turnosPoison', 'turnosStun') nunca podem assumir valores negativos.

### 3.2. Efeitos de Status por Turno
* **processarEfeitosTurno():** Aplica dano contínuo no turno. Se 'turnosBurn > 0', reduz 1 de HP e decrementa o contador. A mesma regra vale para 'turnosPoison'. Retorna o dano total sofrido no turno.
* **estaAtordoado():** Verifica se 'turnosStun > 0'. Caso positivo, decrementa 1 turno e retorna 'true', indicando que a entidade perde a ação naquele turno.

### 3.3. Inventário e Armas (Player)
* **Poção de HP (potionHp):** Consome 1 unidade de 'potionsHp' e recupera até **5 de HP**, desde que o jogador tenha poções disponíveis e não esteja com o HP cheio.
* **Poção de Estamina (potionStm):** Consome 1 unidade de 'potionsStm' e recupera até **3 de STM**, com as mesmas validações de estoque e limite máximo.
* **Troca de Arma (trocarArma):** Alterna o atributo 'arma' entre '0' e '1', reconfigurando os quatro slots de habilidades do jogador:
  * Arma '0' (padrão no construtor): habilidades de ID 1, 2, 3 e 4.
  * Arma '1': habilidades de ID 5, 6, 7 e 8.

### 3.4. Fluxo de Combate

#### Ataque do Jogador
1. Abre conexão com 'rpg.db' e busca a 'Habilidade' pelo 'id' via 'HabilidadeRepository'.
2. Verifica se o jogador possui 'stm' suficiente para o 'custo' da habilidade; se sim, desconta o custo.
3. **Teste de Esquiva:** Rola um dado de 20 lados ('1' a '20'). Se o resultado for menor ou igual à 'agility' do monstro, o ataque erra e retorna '0'.
4. **Cálculo de Dano e Fraqueza:** Se o 'tipo' da habilidade for igual à 'fraqueza' do monstro, o dano é dobrado, o dano é subtraído do HP do monstro.
5. **Aplicação de Efeitos:** Conforme as flags da habilidade, aplica:
   * 'burn': 2 turnos de queimadura no alvo.
   * 'posion': 3 turnos de envenenamento no alvo.
   * 'stun': 1 turno de atordoamento no alvo.
   * 'lifesteal': recupera 2 de HP para o atacante.
   * 'stmSteal': rouba 1 de STM do alvo, se o alvo tiver estamina maior do que 0, e transfere para o atacante.
6. Fecha a conexão com o banco no bloco 'finally' e retorna o dano causado.

#### Ataque do Monstro
1. Filtra os slots 'ataque1' a 'ataque4' que possuem ID maior que '0'.
2. Sorteia aleatoriamente um dos ataques válidos e carrega a 'Habilidade' correspondente no banco 'rpg.db'.
3. Executa o mesmo teste de esquiva (d20 contra player.getAgility()).
4. Aplica o dano base (sem multiplicador de fraqueza) e os mesmos efeitos especiais ('burn', 'posion', 'stun', 'lifesteal', 'stmSteal') no jogador, encerrando a conexão no bloco 'finally'.

---

## 4. Persistência de Dados (Repositório)
As classes 'PlayerRepository', 'MonstroRepository' e 'HabilidadeRepository' seguem um padrão uniforme:
* **Inicialização:** Recebem uma instância de 'Database', criam o 'Dao' correspondente via 'DaoManager.createDao' e garantem a criação automática da tabela no SQLite.
* **Operações CRUD:** Implementam 'create', 'update', 'delete', 'loadFromId' e 'loadAll', encapsulando o tratamento de 'SQLException'.
* **Cache em Memória:** Mantêm uma lista ('loadedPlayers', 'loadedMonstros', 'loadedHabilidades') e uma referência para o último objeto carregado/criado, sincronizando adições e remoções com o banco.

---

