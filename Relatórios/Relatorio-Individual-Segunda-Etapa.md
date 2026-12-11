# Relatório Individual do Projeto

**Autor:** Jhonathan de Oliveira Silva  
**Matrícula:** 202602988  
**Cargo:** Líder Técnico da Equipe  

## Introdução ao Projeto

O projeto desenvolvido pela equipe tem como objetivo criar um jogo completo na linguagem de programação Java, a fim de colocar em prática os conhecimentos adquiridos na disciplina de Programação Orientada a Objetos (POO). Com temática medieval e perspectiva visual *top-down* 3/4, a narrativa acompanha um aventureiro que deve explorar uma masmorra para derrotar o chefe final na última sala.

A estrutura do jogo conta com 11 cenários divididos em 4 andares distintos: o primeiro andar representa o mundo exterior; o segundo é a Cripta dos Mortos-Vivos, composta por 3 salas; o terceiro corresponde às Profundezas, com 4 salas; e, por fim, o quarto andar é a Caverna do Dragão, que possui 2 salas. Para tornar a progressão dinâmica e imersiva, o sistema também implementa um combate interativo por turnos, que exige decisões estratégicas nos confrontos, acompanhado por uma trilha sonora dedicada que ambienta a exploração dos diferentes andares e intensifica o clima das batalhas.

## Divisões de Tarefas e Acompanhamento da Equipe

O acompanhamento da equipe e a definição de prazos ocorreram principalmente por meio de grupos no WhatsApp, enquanto a divisão de tarefas foi definida em reuniões realizadas na plataforma Discord. Nesses encontros, foram estabelecidos os tópicos prioritários do projeto e selecionados os integrantes mais adequados para executar cada atividade.

Para centralizar o desenvolvimento e acompanhar o progresso técnico, a equipe utilizou o repositório do GitHub como ferramenta principal de controle de versão. Por meio do histórico de *commits* e da organização dos arquivos no projeto, foi possível monitorar as alterações feitas no código-fonte em Java e na documentação, garantindo a integração das entregas e a rastreabilidade da produção individual de cada membro.

## Contribuições Pessoais no Desenvolvimento do Projeto

As principais contribuições para o projeto nas quais atuei foram a criação dos cenários jogáveis onde se passa a ambientação do jogo. Foram desenvolvidos 11 mapas distintos utilizando o programa gratuito Tiled, com componentes visuais obtidos gratuitamente na internet em sites como *Itch.io* e *OpenGameArt.org* e editados pela equipe quando necessário. Além disso, atuei na implementação das áreas de colisão e transição entre mapas, nas versões iniciais do código contendo essas funcionalidades e na trilha sonora, tanto na aquisição das faixas quanto na correção de bugs.

### Criação dos Mapas

Os mapas que compõem o jogo foram criados manualmente com o programa gratuito Tiled, utilizando *tilesets* gratuitos obtidos na internet e adaptados pela equipe. O jogo contém 11 mapas totalmente únicos, desenvolvidos com diferentes camadas de blocos para proporcionar profundidade visual ao cenário.

**Commits de organização e vinculação das pastas dos mapas ao projeto:**
* `0fa3d22fed6cd599ea48b32b0b961e248f8965d5`
* `225e2084e2a3ff97086bb5cc40eafb33d586da65`

### Criação das Áreas de Colisões e Transições

As áreas de colisão e transição foram definidas no Tiled utilizando uma camada de objetos para desenhar retângulos nos locais desejados e adicionar propriedades personalizadas a eles. Os retângulos de colisão possuem a propriedade colisao com valor true, enquanto os retângulos de transição possuem a propriedade transicao, cujo valor varia entre "avancar" e "voltar", dependendo de sua localização.

Também foi necessário realizar ajustes na renderização dos mapas para que a câmera se adequasse às dimensões de cada cenário e centralizasse o personagem corretamente.

**Commits de implementação das colisões, transições e ajustes de câmera:**
* `c4fe8ce21df676548d48f21e559bc6b59582c4ef`
* `e3efd6544a868aaeaba6369070a84a6d584e404f`

Durante o processo de testes dos mapas, foram encontrados alguns bugs envolvendo as camadas de colisão, os quais foram corrigidos por meio do redimensionamento dos retângulos.

**Commit de correção de bugs nas colisões:**
* `d9fb17c450ee70a6dfc7a1a670ea211d414f322b`

### Atuação na Composição da Trilha Sonora

O sistema base de áudio foi desenvolvido pelo responsável pelo *back-end*, e minha contribuição consistiu na aquisição das faixas musicais utilizadas (obtidas gratuitamente no site *Pixabay Music*) e na vinculação das músicas às trocas de mapa. Além disso, realizei a correção de um bug crítico no qual a música não era encerrada quando o personagem principal morria, fazendo com que os áudios se sobrepusessem ao iniciar uma nova partida.

**Commits de integração da trilha sonora e correção de sobreposição de áudio:**
* `24e8ad6a984f87499827684abb138e54b551e868`
* `00c88f8080323cc39d5fca0cad41c8ff03701b96`

## Principais Aprendizados e Objetivos Alcançados

Os principais aprendizados ao desenvolver o projeto em conjunto com a equipe envolveram a utilização de ferramentas profissionais do dia a dia, como o VS Code e o GitHub, para compartilhar em tempo real o andamento das entregas e fortalecer o trabalho colaborativo. Além disso, a experiência proporcionou uma visão prática sobre o processo de criação de um jogo, incluindo o uso da ferramenta Tiled e a busca e adaptação de *assets* gratuitos, como *tilesets* e trilhas sonoras. Por fim, o projeto permitiu aplicar os conceitos de Programação Orientada a Objetos em um contexto real, especialmente na estruturação de diferentes classes e métodos que interagem em conjunto dentro de um mesmo pacote.