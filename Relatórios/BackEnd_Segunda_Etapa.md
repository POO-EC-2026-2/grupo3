    # Relatório de Contribuições Individuais

    **Discente:** Wictor Hugo Damasceno de Oliveira

    **Matrícula:** 202604069

    ------------------------------------------------------------------------

    ## 1. Implementação dos repositórios de Player, Monstro e Habilidade

    ### Contribuição

    Desenvolvimento dos repositórios `PlayerRepository`, `MonstroRepository`
    e `HabilidadeRepository`, responsáveis pelo gerenciamento dos dados de
    jogadores, monstros e habilidades, utilizando ORMLite para realizar a
    comunicação com o banco de dados SQLite.

    A implementação utiliza o padrão Repository para centralizar as
    operações de persistência, permitindo criar, atualizar, excluir e
    recuperar entidades por meio de seus IDs, sem espalhar consultas ao
    banco de dados pelas demais classes do jogo.

    ### Impacto no desenvolvimento

    -   Facilitou o acesso e a reutilização dos dados das entidades.
    -   Reduziu a dependência direta do banco de dados nas demais partes do
        sistema.
    -   Melhorou a organização e a manutenção do código.
    -   Facilitou a integração entre os dados armazenados e as mecânicas do
        jogo.

    ### Principais aprendizados

    Aprofundei meus conhecimentos sobre o padrão Repository, persistência de
    dados e integração entre Java, SQLite e ORMLite. Também compreendi
    melhor a importância da separação de responsabilidades.

    Durante os testes, precisei corrigir problemas relacionados à
    atualização, exclusão e sincronização de diferentes instâncias de uma
    mesma entidade. Isso me ensinou que um código aparentemente finalizado
    não está necessariamente livre de erros, sendo fundamental testar,
    revisar e aprimorar continuamente as implementações.

    ------------------------------------------------------------------------

    ## 2. Implementação das mecânicas de combate e efeitos de status

    **Commit:** [feat stats effect / refactoring entidades and
    Player](https://github.com/POO-EC-2026-2/grupo3/commit/0f5b81f72e883aed7c80cb8d23440be75f337a45)

    ### Contribuição

    Desenvolvi grande parte da lógica de combate do RPG, incluindo o sistema
    de desvio baseado em agilidade. Nele, uma rolagem aleatória de 1 a 20 é
    comparada com a agilidade do alvo para determinar se o ataque será
    evitado.

    Também implementei a lógica de ataque dos monstros, que possuem quatro
    espaços de habilidades. O sistema reúne as habilidades disponíveis e
    escolhe aleatoriamente uma delas para executar o ataque contra o
    jogador.

    Outra parte importante foi a implementação dos efeitos de status nas
    habilidades:

    -   **Burn:** causa dano contínuo durante dois turnos.
    -   **Poison:** causa dano contínuo durante três turnos.
    -   **Stun:** impede o alvo de atacar durante um turno.
    -   **Lifesteal:** recupera dois pontos de vida do atacante.
    -   **STM Steal:** transfere um ponto de stamina do alvo para quem
        realizou o ataque.

    Esses efeitos são ativados de acordo com as propriedades de cada
    habilidade, permitindo que diferentes ataques tenham consequências
    distintas.

    ### Impacto no desenvolvimento

    Essas implementações tornaram o combate mais dinâmico e estratégico,
    pois os confrontos deixaram de depender apenas da quantidade de dano
    causado. A agilidade passou a permitir a esquiva de ataques, enquanto os
    efeitos de status acrescentaram consequências que podem influenciar os
    turnos seguintes.

    Além disso, a escolha aleatória das habilidades dos monstros aumentou a
    variedade dos confrontos, tornando seus comportamentos menos
    previsíveis.

    ### Principais aprendizados

    Aprofundei meus conhecimentos em lógica de programação, geração de
    valores aleatórios, manipulação de listas e controle de estados durante
    a execução do combate.

    O principal aprendizado foi compreender como diferentes mecânicas
    precisam funcionar em conjunto. Foi necessário considerar a interação
    entre atributos, dano, stamina e efeitos de status para que cada ação
    produzisse o resultado esperado.

    ------------------------------------------------------------------------

    ## 3. Refatoração da classe Player e implementação da interface Inventario

    ### Contribuição

    Realizei a refatoração da classe `Player`, fazendo com que ela herdasse
    da classe `Entidade` os atributos e comportamentos comuns aos
    personagens, como vida, stamina, agilidade e espaços de habilidades.
    Isso evitou a duplicação de código entre jogadores e monstros.

    Também criei a interface `Inventario`, que estabelece três operações:
    utilização de poções de vida, utilização de poções de stamina e troca de
    armas. A classe `Player` implementa essas operações.

    Na utilização das poções, o código verifica se o jogador possui unidades
    disponíveis e se o atributo ainda pode ser recuperado, evitando
    ultrapassar seus valores máximos. Já a troca de armas alterna entre
    espada e martelo de guerra, modificando os quatro IDs de habilidades
    utilizados pelo jogador.

    ### Impacto no desenvolvimento

    A refatoração tornou a estrutura das entidades mais organizada e
    reutilizável. A interface `Inventario` também separou a definição das
    operações de inventário de sua implementação, facilitando futuras
    expansões, como a inclusão de outros personagens com funcionalidades
    semelhantes.

    Essas mudanças ampliaram as possibilidades de interação do jogador e
    facilitaram a manutenção das funcionalidades relacionadas aos seus
    recursos e equipamentos.

    ### Principais aprendizados

    Com essa implementação, aprofundei meus conhecimentos sobre herança,
    interfaces e encapsulamento em Java. Compreendi como a herança permite
    compartilhar características entre classes, enquanto as interfaces
    estabelecem um conjunto de operações que uma classe deve implementar.

    Também aprendi a importância de validar as condições de cada ação,
    garantindo que o jogador não utilize poções inexistentes ou ultrapasse
    os limites de seus atributos.

    ------------------------------------------------------------------------

    ## 4. Implementação da trilha sonora e dos efeitos sonoros

    **Commit:** `feat soundtrack/sound effects`

    ### Contribuição

    Implementei o suporte à trilha sonora e aos efeitos sonoros do jogo,
    adicionando reprodução de música de fundo e sons associados a ações e
    eventos da interface e do combate.

    O controle do áudio foi centralizado na classe `AudioSettings`, que
    disponibiliza métodos para consultar se a música e os efeitos sonoros
    estão habilitados e para reproduzir efeitos sonoros respeitando essas
    configurações.

    Entre os métodos utilizados estão `AudioSettings.isMusicaLigada()`,
    `AudioSettings.isSonsLigados()` e `AudioSettings.tocarSom(Sound)`.

    ### Impacto no desenvolvimento

    A implementação tornou a experiência de jogo mais completa e imersiva,
    oferecendo retorno sonoro às ações do jogador e uma trilha sonora
    durante a execução do jogo.

    A centralização do controle de áudio também facilitou a integração dos
    sons em diferentes partes do projeto e tornou mais simples realizar
    alterações futuras.

    ### Principais aprendizados

    Aprofundei meus conhecimentos sobre reprodução e gerenciamento de áudio
    no jogo, além de compreender a importância de centralizar configurações
    compartilhadas em uma classe responsável por esse controle. Também
    trabalhei na integração entre os eventos da interface e a reprodução dos
    efeitos sonoros.

    ------------------------------------------------------------------------

    ## 5. Implementação das opções de áudio

    **Commit:** `feat sound options`

    ### Contribuição

    Implementei opções para que o jogador possa ligar e desligar
    separadamente a música e os efeitos sonoros do jogo.

    Os controles da interface são integrados à classe `AudioSettings`,
    utilizando seus métodos para alterar o estado das configurações de
    áudio. Também adicionei um submenu de opções ao menu de pausa
    (`PauseMenuOverlay`).

    Ao selecionar **OPÇÕES** no menu de pausa, os botões principais dão
    lugar aos controles de **MÚSICA** e **SONS**, além da opção **VOLTAR**,
    que permite retornar à tela principal do menu de pausa.

    ### Impacto no desenvolvimento

    Essa implementação deu ao jogador maior controle sobre sua experiência,
    permitindo ajustar a música e os efeitos sonoros sem precisar sair do
    jogo.

    Além disso, a integração com `AudioSettings` manteve a interface
    conectada a um ponto central de gerenciamento das configurações,
    evitando que cada tela precisasse controlar o áudio de maneira
    independente.

    ### Principais aprendizados

    Com essa implementação, reforcei meus conhecimentos sobre integração
    entre interface e lógica de aplicação, organização de estados e
    reutilização de métodos. Também compreendi a importância de oferecer
    opções de configuração ao jogador e de garantir que essas opções sejam
    respeitadas pelos diferentes componentes do jogo.

