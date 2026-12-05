### Relatório Individual -- Projeto POO

Autor: Jhonathan de Oliveira Silva    
Matrícula: 202602988   
Cargo: Líder de Equipe

## Introdução ao Projeto

    O projeto desenvolvido pela equipe tem como objetivo criar um jogo completo na linguagem de programação Java, a fim de colocar em prática os conhecimentos adquiridos na disciplina de Programação Orientada a Objetos (POO). Com temática medieval e perspectiva visual *top-down* 3/4, a narrativa acompanha um cavaleiro que deve explorar uma masmorra para derrotar o chefe final na última sala.  
   A estrutura do jogo conta com 11 cenários divididos em 4 andares distintos: o primeiro andar representa o mundo exterior; o segundo é a Cripta dos Mortos-Vivos, composta por 3 salas; o terceiro corresponde às Profundezas, com 4 salas; e, por fim, o quarto andar é a Caverna do Dragão, que possui 2 salas. Para tornar a progressão dinâmica, o sistema também implementa batalhas interativas por turnos.  
  

## Contribuições Pessoais no Desenvolvimento do Projeto

   As principais tarefas nas quais atuei foram o acompanhamento e o auxílio à equipe, além da criação dos mapas e cenários onde se passa a aventura do cavaleiro, os quais foram construídos por meio do programa Tiled, disponível gratuitamente na web. Os componentes utilizados foram baixados em plataformas como o itch.io (na categoria Tileset e no perfil do criador Cainos) e, posteriormente, editados pelo desenvolvedor *front-end* da equipe. Os mapas foram criados com diversas camadas: as camadas de blocos, destinadas aos elementos visuais do cenário, como chão e paredes; e as camadas de objetos, que comportam as áreas de colisão e as zonas de transição por onde o jogador viaja entre os diferentes mapas.   
  Além disso, atuei na programação das áreas de colisão para impedir que o jogador atravesse os limites do mapa e os elementos do cenário, como paredes e árvores. Essas colisões foram delimitadas por meio de retângulos no Tiled, enquanto o código em Java busca pelas camadas nomeadas como "Colisões" para identificar os retângulos que atuam como barreiras. Em seguida, o sistema verifica se o retângulo que representa o espaço ocupado pelo personagem entra em contato com algum desses retângulos de colisão. Caso isso ocorra, o método retorna true, bloqueando a movimentação do jogador para aquela região; caso contrário, o método retorna false e o deslocamento ocorre normalmente. A implementação correta dessas colisões é fundamental para garantir uma boa experiência de jogo, evitando *bugs* como atravessar paredes e objetos ou sair das bordas do cenário.  
    Outro ponto importante foi a definição da posição inicial do jogador, garantindo que ele não apareça dentro de uma parede, bem como a programação das transições entre os mapas, que atuam de maneira análoga às camadas de colisão. As camadas de transição são camadas de objetos que contêm retângulos configurados especificamente para a troca de cenário, sendo que cada mapa possui esses retângulos posicionados em suas respectivas saídas e entradas. Além disso, cada campo de transição recebe uma propriedade nomeada como "avancar" ou "voltar". Como os mapas foram armazenados em um *array* (vetor), o código verifica se o jogador entrou em contato com uma área de transição e, caso o toque ocorra, o método lê a propriedade daquela zona para identificar se a ação é avançar ou voltar, percorrendo o vetor para carregar o mapa correspondente àquela área. 

 ## Aprendizados e Considerações Finais 

    Ao longo do desenvolvimento do projeto, houve o contato real e a implementação prática da Programação Orientada a Objetos no dia a dia, fortalecendo a experiência com a linguagem Java. Além disso, o trabalho proporcionou o aprendizado na criação de mapas utilizando *tilesets* e ferramentas específicas, como o Tiled, bem como a compreensão de todo o funcionamento por trás da construção de um jogo completo em equipe, utilizando plataformas como o Discord para comunicação e o GitHub para o compartilhamento e versionamento do projeto em tempo real.

## Futuras Impementações

   Para a entrega final do projeto, estão previstas a adição de novos inimigos, o balanceamento das batalhas e a expansão do conteúdo jogável nas salas finais.
     
  