# Relatório de Produtividade Front-End

**Discente:** João Martins Matos

**Área de atuação:** Desenvolvimento Front-End

------------------------------------------------------------------------

## 1. Estrutura inicial do projeto e implementação da tela de exploração

**Commit relacionado:** `feat: adicionando os arquivos do LibGDX... mapa de teste, menus e controles de movimentação.`

### Contribuição

Realizei a estruturação inicial da parte visual do jogo utilizando LibGDX, organizando os componentes responsáveis pela apresentação e interação do jogador com o ambiente. Essa etapa incluiu a criação das telas, dos renderizadores e dos controladores necessários para iniciar a exploração do mapa.

Também implementei a apresentação do mapa de teste, utilizando arquivos TMX e o sistema de renderização do LibGDX. A organização separa elementos como `ExplorationScreen`, `MapRenderer`, `PlayerRenderer` e `PlayerController`, mantendo a apresentação gráfica e os controles distribuídos de acordo com a arquitetura MVC.

A movimentação do personagem foi configurada para responder aos comandos do teclado, com verificação de colisões no mapa. A câmera acompanha o jogador durante a exploração, respeitando os limites da área do mapa para evitar que a visualização ultrapasse o cenário.

### Impacto no desenvolvimento

- Estabeleceu a base visual e interativa necessária para executar o jogo.
- Permitiu explorar o mapa e movimentar o personagem por meio dos controles.
- Organizou a comunicação entre tela, renderizadores, controladores e modelo do jogador.
- Facilitou a inclusão posterior de inimigos, interfaces e outras mecânicas sem concentrar toda a implementação em uma única classe.

### Principais aprendizados

A implementação permitiu aprofundar os conhecimentos sobre LibGDX, arquitetura MVC, renderização de mapas e tratamento de entrada do teclado. Também evidenciou a importância de manter a lógica de movimentação separada da responsabilidade de desenhar os elementos na tela.

Durante os ajustes, foi necessário lidar com coordenadas do mapa, limites da câmera e colisões. Esses pontos reforçaram a necessidade de testar a movimentação em conjunto com o cenário, pois alterações em uma dessas partes podem afetar diretamente a experiência de exploração.

------------------------------------------------------------------------

## 2. Implementação da tela inicial e organização da navegação entre telas

### Contribuição

Desenvolvi a tela inicial do jogo, responsável por apresentar o ponto de entrada da aplicação antes de iniciar a exploração. Também configurei a inicialização da aplicação para abrir essa tela por meio da classe principal `DGCrawlerGame`, utilizando a estrutura de telas do LibGDX.

A navegação foi organizada para permitir a transição entre o menu inicial e a tela de exploração, mantendo cada tela responsável por sua própria apresentação e interações. Essa organização também permite expandir posteriormente o menu com outras opções sem misturar seu código com a lógica principal do jogo.

### Impacto no desenvolvimento

- Criou um ponto de entrada visual para o jogador.
- Separou a apresentação do menu da experiência de exploração.
- Facilitou a navegação entre as telas e a manutenção da inicialização do jogo.
- Deixou a estrutura preparada para receber novas opções de interface.

### Principais aprendizados

A implementação reforçou o entendimento do ciclo de vida das telas no LibGDX e da responsabilidade da classe principal na troca entre elas. Também demonstrou a importância de organizar a navegação desde o início, evitando que a lógica de diferentes telas fique concentrada em uma única classe.

------------------------------------------------------------------------

## 3. Implementação do menu de pausa

### Contribuição

Desenvolvi o menu de pausa integrado à tela de exploração, utilizando componentes de interface do Scene2D. O menu é exibido sobre o mapa, sem substituir completamente a tela em que o jogador está, permitindo retomar a partida no mesmo contexto em que ela foi interrompida.

A abertura e o fechamento do menu são controlados pela tecla `ESC`. Enquanto a pausa está ativa, a movimentação do jogador fica suspensa, impedindo que os comandos de exploração continuem sendo processados em segundo plano.

Também foram realizados ajustes de posicionamento e dimensionamento da interface para manter sua apresentação coerente com a resolução virtual utilizada pelo jogo.

### Impacto no desenvolvimento

- Permitiu interromper e retomar a exploração sem reiniciar a tela ou perder a posição atual.
- Evitou que o personagem continuasse se movimentando enquanto o menu estivesse aberto.
- Reaproveitou a tela de exploração como fundo do menu, mantendo o contexto visual da partida.
- Criou uma estrutura de interface que pode receber outras opções futuramente.

### Principais aprendizados

Essa etapa aprofundou o uso do Scene2D, a organização de elementos sobrepostos e o controle dos estados da exploração. Também exigiu atenção à ordem de atualização e renderização: não basta exibir visualmente o menu, pois a lógica de movimentação precisa respeitar o estado de pausa.

------------------------------------------------------------------------

## 4. Implementação da interface de batalha

### Contribuição

Desenvolvi a interface visual utilizada durante os confrontos, integrando os elementos de combate à tela de exploração. A proposta adotada mantém a batalha no próprio mapa, sem encaminhar o jogador para uma tela de combate completamente separada. Durante o confronto, a interface apresenta os combatentes e disponibiliza as ações necessárias para executar os turnos.

A interface inclui os indicadores de vida e stamina do jogador e as barras de vida dos inimigos, além das opções de **Ataque**, **Habilidade** e **Inventário**. Quando há mais de um inimigo no confronto, a organização visual considera a apresentação dos adversários simultaneamente e permite manter a identificação dos alvos.

A estrutura da interface foi preparada para suportar até três inimigos em uma mesma batalha, considerando também a possibilidade de encontros em que um chefe invoque outros adversários. Foram realizados ajustes na disposição dos painéis dos inimigos, no espaçamento entre os elementos e no posicionamento das barras para evitar sobreposições e contato visual inadequado com as bordas da tela.

### Impacto no desenvolvimento

- Tornou as ações de combate acessíveis por meio de uma interface integrada ao cenário.
- Permitiu acompanhar os recursos do jogador e dos inimigos durante os turnos.
- Preparou a apresentação para batalhas com múltiplos adversários, mantendo o limite visual de três inimigos.
- Melhorou a leitura das informações de combate por meio de ajustes de alinhamento, espaçamento e posicionamento.
- Ajudou a integrar a lógica de combate à experiência de exploração sem interromper a continuidade visual do mapa.

### Principais aprendizados

O desenvolvimento exigiu trabalhar com posicionamento de componentes, dimensões de tela, atualização de informações e sincronização entre a interface e o estado do combate. Um dos principais aprendizados foi perceber que a interface precisa considerar não apenas a situação com um inimigo, mas também cenários com vários adversários, incluindo a remoção de um inimigo derrotado sem deslocar incorretamente os demais elementos.

Também foi necessário revisar limites de índices e quantidades de componentes para que a interface permanecesse compatível com o número máximo de inimigos previsto.

------------------------------------------------------------------------

## 5. Implementação dos ícones, marcadores e elementos visuais da interface

### Contribuição

Trabalhei na inclusão e no posicionamento dos recursos gráficos utilizados para identificar ações e opções disponíveis ao jogador. Essa parte envolveu a utilização de ícones e imagens como elementos de apoio à navegação pelas interfaces, especialmente nos componentes relacionados ao inventário e ao combate.

Também foi incorporado o marcador visual do inventário, utilizando o recurso `inventario/marcador.png`, para indicar a opção atualmente selecionada. O marcador foi integrado ao posicionamento dos itens da interface, permitindo destacar visualmente a seleção sem depender apenas de alterações no texto.

Foram feitos ajustes nos tamanhos, nas posições e na escala dos elementos para preservar a legibilidade e manter a consistência da interface na resolução virtual de 640 × 360 pixels.

### Impacto no desenvolvimento

- Facilitou a identificação visual das opções e ações disponíveis.
- Tornou a seleção de itens do inventário mais clara por meio de um marcador gráfico.
- Melhorou a consistência visual entre os diferentes componentes da interface.
- Reduziu problemas de alinhamento e dimensionamento em uma resolução de tela fixa.

### Principais aprendizados

Essa implementação reforçou a importância de tratar os recursos gráficos como parte funcional da interface, e não apenas como elementos decorativos. O posicionamento de um ícone ou marcador precisa acompanhar corretamente o componente que representa, inclusive quando a seleção muda ou a quantidade de opções disponíveis é diferente.

------------------------------------------------------------------------

## 6. Implementação dos sprites e animações do jogador

### Contribuição

Implementei a apresentação animada do personagem principal a partir dos sprites disponibilizados para o projeto. A estrutura contempla a animação de repouso e a animação de caminhada, com seleção dos quadros de acordo com a direção do movimento.

A animação de caminhada utiliza uma sequência de oito quadros, com intervalo aproximado de 0,10 segundo entre os quadros. O renderizador do jogador é responsável por selecionar e desenhar a região correspondente do sprite, enquanto o controlador fornece as informações necessárias sobre a movimentação.

Também foram realizados ajustes de filtragem, escala e posicionamento do sprite para que o personagem fosse exibido de maneira adequada em relação ao mapa e aos elementos do cenário.

### Impacto no desenvolvimento

- Substituiu a apresentação estática do personagem por animações de movimento e repouso.
- Tornou a direção do deslocamento perceptível visualmente.
- Separou o controle da movimentação da seleção e renderização dos quadros de animação.
- Melhorou a integração visual entre o personagem e o mapa.

### Principais aprendizados

O trabalho com spritesheets permitiu aprofundar os conhecimentos sobre recorte de regiões de textura, sequência de quadros e temporização de animações. Também demonstrou a importância de sincronizar a animação com o estado real do personagem, para evitar que a caminhada continue sendo exibida quando o jogador está parado.

------------------------------------------------------------------------

## 7. Implementação da estrutura de animações dos monstros

### Contribuição

Desenvolvi a estrutura visual responsável por apresentar os monstros no mapa e associar suas animações aos estados e às direções de cada personagem. A implementação utiliza componentes como `MonstroRenderer`, `MonstroAnimacao`, `MonstroAnimacaoFactory` e os enumeradores de estado, direção e tipo de animação.

A estrutura contempla categorias de animação como repouso, caminhada, corrida, sono, despertar, ataque, dano e morte, de acordo com os recursos disponíveis para cada monstro. As animações são organizadas por direção, permitindo utilizar os quadros adequados conforme a orientação do personagem. Também foi considerada a possibilidade de recorrer a uma direção alternativa quando determinado conjunto de sprites não possui todas as direções.

Para o zumbi, foram integrados recursos de animação de repouso, caminhada e ataque, além dos sprites de morte disponíveis. A organização foi pensada para permitir a inclusão de outras espécies sem exigir uma implementação completamente diferente para cada uma delas.

### Impacto no desenvolvimento

- Deu movimento aos monstros apresentados no mapa.
- Associou as animações aos estados e às direções dos personagens.
- Criou uma estrutura reutilizável para cadastrar animações de diferentes espécies.
- Facilitou a inclusão gradual de novos monstros e de conjuntos de sprites específicos.
- Permitiu representar visualmente ações importantes, como atacar, receber dano e ser derrotado.

### Principais aprendizados

Essa etapa aprofundou o uso de `Animation`, `TextureRegion`, mapas de enumerações e organização de recursos gráficos. Um dos principais desafios foi lidar com diferenças entre os conjuntos de sprites: alguns possuem animações em várias direções, enquanto outros apresentam apenas parte delas ou seguem um formato visual próprio.

A implementação mostrou a importância de validar os recursos carregados e verificar se existe pelo menos uma direção disponível antes de registrar uma animação. Também reforçou a necessidade de manter uma estrutura genérica para os casos comuns e tratar separadamente apenas os monstros que realmente possuem características visuais distintas.

------------------------------------------------------------------------

## 8. Efeitos visuais de ataque e feedback de dano

### Contribuição

Trabalhei na integração dos efeitos visuais utilizados durante os ataques. Os efeitos de ataque são recursos gráficos separados dos sprites principais dos personagens e devem ser desenhados sobre o alvo atingido, preservando a animação normal do personagem durante a ação.

A estrutura considera os efeitos de ataque do inimigo sobre o jogador e os efeitos dos ataques de espada ou martelo sobre o monstro atingido. Também foi mantido o feedback visual de dano por meio da alteração temporária da aparência do alvo, com o efeito de piscada vermelha.

### Impacto no desenvolvimento

- Tornou os ataques mais perceptíveis durante os confrontos.
- Diferenciou visualmente a animação do personagem do efeito aplicado ao alvo.
- Ajudou a comunicar quando um personagem recebe dano.
- Permitiu associar efeitos específicos ao tipo de ataque utilizado.

### Principais aprendizados

A integração desses efeitos exigiu atenção à posição, à escala e ao tempo de exibição das imagens. Também foi importante distinguir a animação principal do personagem dos efeitos temporários de combate, para que um recurso não substituísse indevidamente o outro.

------------------------------------------------------------------------

## 9. Implementação da interface e das interações do inventário

### Contribuição

Desenvolvi a interface de inventário e sua integração com as ações disponíveis durante o jogo. A estrutura apresenta as opções de utilização de poções de vida, utilização de poções de stamina e troca de arma, organizando os itens de forma que o jogador consiga identificar a opção selecionada.

A interface utiliza o marcador gráfico para destacar a seleção atual e apresenta os recursos disponíveis de acordo com as informações do jogador. As interações foram integradas às operações previstas para o inventário, incluindo a utilização de poções e a alternância entre espada e martelo.

No contexto do combate, o inventário também funciona como uma das ações disponíveis no turno, respeitando as regras definidas para o uso de itens e a troca de equipamento.

### Impacto no desenvolvimento

- Reuniu em uma interface as principais opções de gerenciamento dos recursos do jogador.
- Facilitou a seleção de itens e equipamentos.
- Conectou a apresentação visual do inventário às operações disponibilizadas pelo modelo do jogador.
- Permitiu utilizar itens e trocar armas durante a experiência de jogo, respeitando as regras de combate.

### Principais aprendizados

O desenvolvimento reforçou a importância de manter a interface sincronizada com os dados do jogador. A quantidade de poções, os recursos disponíveis e a arma equipada precisam ser representados corretamente após cada interação. Também foi necessário considerar estados em que uma opção não pode ser utilizada, evitando que a interface apresente como disponível uma ação sem recursos suficientes.

------------------------------------------------------------------------

## 10. Integração dos monstros ao mapa e aos sistemas de exploração

### Contribuição

Participei da integração dos monstros com o mapa de exploração, utilizando a camada de objetos destinada aos pontos de surgimento dos inimigos no arquivo TMX. O controlador de monstros interpreta esses pontos e organiza a criação das instâncias que serão apresentadas no cenário.

A implementação conecta a posição definida no mapa às informações dos monstros e aos componentes responsáveis por sua atualização e renderização. Também foram realizados ajustes para que os inimigos pudessem ser apresentados no ambiente e interagir com a presença do jogador de acordo com os estados e alcances definidos para a exploração e o combate.

### Impacto no desenvolvimento

- Permitiu posicionar inimigos diretamente no mapa, sem depender de coordenadas espalhadas pelo código.
- Aproximou a configuração do cenário da lógica de surgimento dos monstros.
- Facilitou a inclusão e a alteração dos pontos de surgimento pelo mapa.
- Contribuiu para conectar exploração, comportamento dos inimigos e início dos confrontos.

### Principais aprendizados

Essa etapa exigiu compreender a leitura de camadas e objetos do Tiled, a conversão de coordenadas e a integração entre os dados do mapa e os modelos utilizados pelo jogo. Também evidenciou a importância de validar os objetos carregados e a correspondência entre os identificadores definidos no mapa e os dados disponíveis no sistema.

------------------------------------------------------------------------

## 11. Ajustes, integração e testes da experiência de jogo

### Contribuição

Ao longo do desenvolvimento, realizei ajustes de integração entre as telas, os controladores, os renderizadores e os componentes de interface. Essa etapa incluiu a correção de problemas de posicionamento de elementos, atualização de informações, apresentação de múltiplos inimigos e sincronização entre as animações e os estados do jogo.

Também foram realizados testes após a integração de alterações desenvolvidas em conjunto com os demais integrantes. Esses testes envolveram a execução do projeto, a verificação do surgimento do jogador e dos monstros, a movimentação no mapa, a abertura do menu de pausa, o funcionamento do inventário e a entrada e conclusão de batalhas.

### Impacto no desenvolvimento

- Aumentou a estabilidade da experiência visual e das interações.
- Ajudou a identificar incompatibilidades introduzidas durante a integração de alterações.
- Melhorou a apresentação de elementos da interface em diferentes situações de jogo.
- Reduziu problemas que poderiam comprometer a continuidade da exploração ou do combate.

### Principais aprendizados

Os testes demonstraram que funcionalidades desenvolvidas separadamente podem apresentar problemas quando são integradas. Por isso, tornou-se importante validar não apenas cada componente isolado, mas também seu comportamento em conjunto com os demais sistemas.

Também foi possível aprofundar a prática de depuração de erros, leitura de exceções e revisão de estados e índices utilizados pelas interfaces. Esse processo reforçou que a manutenção e os testes fazem parte do desenvolvimento da funcionalidade, e não apenas de uma etapa posterior à implementação.

------------------------------------------------------------------------

## Considerações finais

As contribuições realizadas no front-end abrangeram a estrutura inicial do jogo, a exploração do mapa, a movimentação do personagem, a tela inicial, o menu de pausa, as interfaces de batalha e inventário, além da integração de sprites, animações e efeitos visuais.

O conjunto dessas implementações estabeleceu a camada de interação e apresentação do DG Crawler, conectando as ações do jogador às mecânicas desenvolvidas no projeto. A organização em telas, controladores e renderizadores também favoreceu a manutenção do código e a expansão gradual das funcionalidades.

O desenvolvimento proporcionou experiência prática com LibGDX, Scene2D, spritesheets, animações, mapas do Tiled, arquitetura MVC e integração entre componentes. Além da implementação das funcionalidades, os ajustes e testes realizados durante a integração foram essenciais para garantir que exploração, inventário e combate funcionassem de maneira consistente.
