# Relatório de Contribuições Individuais

**Discente:** Felipe Veloso de Oliveira

**Matrícula:** 202604044

------------------------------------------------------------------------

## 1. Planejamento e estruturação do processo de QA

### Contribuição

Fiquei responsável pelas atividades de Quality Assurance (QA) e testes
do projeto. Para organizar esse trabalho, criei e adicionei ao
repositório a pasta `QA`, reunindo os documentos e materiais utilizados
na verificação da qualidade do sistema.

Também elaborei o documento `PLANO_DE_TESTES.md`, que estabelece o
objetivo, o escopo, os tipos de testes e a forma de registro dos
problemas encontrados.

O plano contempla a verificação de funcionalidades relacionadas à gestão
de personagens, monstros, inventário e equipamentos, habilidades e
magias, além de missões e objetivos. Foram definidos testes funcionais,
de validação, persistência, integração, regressão e testes
automatizados.

A estrutura da pasta foi organizada para armazenar:

-   **`CasosDeTestes`:** códigos utilizados para reproduzir e verificar
    comportamentos do sistema.
-   **`RelatoriosDeBugs`:** documentação dos problemas identificados e
    das observações realizadas.
-   **`Evidencias`:** imagens e registros que demonstram os resultados
    obtidos durante os testes.
-   **`PLANO_DE_TESTES.md`:** planejamento geral das atividades de QA.

### Impacto no desenvolvimento

A criação dessa estrutura centralizou os materiais de teste no
repositório do projeto, facilitando o acesso da equipe aos casos de
teste, relatórios e evidências.

O plano também estabeleceu um procedimento para documentar os problemas,
incluindo identificação, funcionalidade afetada, descrição, passos para
reprodução, resultado esperado, resultado obtido e situação da correção.

### Principais aprendizados

Aprendi a organizar atividades de QA dentro de um projeto colaborativo,
utilizando documentos Markdown e uma estrutura de diretórios própria
para os materiais de teste.

Também compreendi a importância de registrar os problemas de maneira
reproduzível e objetiva, permitindo que outros integrantes da equipe
entendam o comportamento encontrado e possam investigar sua origem.

------------------------------------------------------------------------

## 2. Desenvolvimento de testes para os repositórios e identificação de falhas

### Contribuição

Desenvolvi e utilizei casos de teste em Java para verificar o
comportamento dos repositórios responsáveis pelo acesso e gerenciamento
dos dados do jogo. O trabalho concentrou-se principalmente nos
repositórios `PlayerRepository`, `MonstroRepository` e
`HabilidadeRepository`.

Uma parte importante dos testes foi verificar se as operações realizadas
no banco de dados também eram refletidas corretamente nas listas
internas utilizadas como cache.

Durante essas verificações, identifiquei problemas que ocorriam quando
uma operação era realizada utilizando uma instância diferente daquela
que permanecia armazenada no cache.

Os principais problemas documentados foram:

-   **BUG-002 --- HabilidadeRepository:** ao excluir uma habilidade
    utilizando outra instância do mesmo registro, o banco de dados era
    atualizado, mas a habilidade permanecia no cache. O relatório
    relaciona o comportamento à ausência de sobrescrita do método
    `equals()` na classe `Habilidade`. O problema foi registrado como
    corrigido.
-   **BUG-003 --- PlayerRepository:** a exclusão de um jogador
    utilizando uma instância diferente removia o registro do banco de
    dados, mas não removia a instância correspondente da lista
    `loadedPlayers`. O problema foi reproduzido e registrado como
    aguardando correção.
-   **BUG-004 --- MonstroRepository:** foi identificado comportamento
    semelhante durante a exclusão de monstros. O registro era removido
    do banco, mas permanecia na lista `loadedMonstros` quando a exclusão
    utilizava uma instância diferente. O problema foi reproduzido e
    registrado como aguardando correção.

Para investigar essas falhas, os testes cadastravam uma entidade,
consultavam seu registro pelo ID, verificavam se as instâncias eram
diferentes e então executavam a operação de exclusão. Em seguida, eram
realizadas verificações separadas para confirmar o estado do banco de
dados e do cache.

### Impacto no desenvolvimento

Os testes permitiram identificar situações em que o banco de dados
apresentava o resultado esperado, mas o estado mantido em memória
permanecia incorreto.

Essa diferença é importante porque outras partes do jogo podem consultar
os objetos carregados no cache e, consequentemente, trabalhar com
informações desatualizadas ou com registros que já foram excluídos do
banco.

A documentação dos casos de reprodução forneceu informações para que os
responsáveis pelo desenvolvimento pudessem localizar e corrigir os
problemas.

### Principais aprendizados

Aprofundei meus conhecimentos sobre testes automatizados em Java,
operações de persistência e funcionamento de repositórios com cache.

O principal aprendizado foi compreender que verificar somente o retorno
de uma consulta ao banco de dados não é suficiente para garantir a
consistência de um repositório. Também é necessário verificar se os
objetos mantidos em memória representam corretamente o estado
persistido.

Além disso, compreendi melhor como a identidade de objetos e a
implementação de `equals()` podem influenciar operações realizadas em
coleções Java.

------------------------------------------------------------------------

## 3. Investigação de falhas de atualização e sincronização do cache

### Contribuição

Além dos problemas relacionados à exclusão, investiguei falhas que
ocorriam durante a atualização de entidades utilizando instâncias
diferentes das que já estavam armazenadas no cache.

Foram documentados dois problemas:

-   **BUG-005 --- MonstroRepository:** o método `update()` atualizava
    corretamente o registro no banco de dados por meio de
    `dao.update(monstro)`, mas não sincronizava as outras instâncias do
    mesmo monstro presentes em `loadedMonstros`. Assim, uma consulta
    posterior ao banco retornava os novos valores, enquanto a instância
    já carregada permanecia com os dados antigos.
-   **BUG-006 --- PlayerRepository:** foi identificado o mesmo tipo de
    problema durante a atualização de jogadores. O banco de dados
    recebia as alterações, mas a outra instância do mesmo jogador
    armazenada em `loadedPlayers` permanecia com os valores anteriores.

Para reproduzir os problemas, os testes cadastravam uma entidade,
carregavam outra instância pelo ID, confirmavam que os objetos eram
diferentes, modificavam os atributos da instância utilizada na
atualização e executavam o método `update()`.

Depois disso, eram verificadas as informações da instância que já estava
no cache. No caso do BUG-005, também foi realizada uma nova consulta por
ID, que retornou o nome `Morcego Gigante` e HP igual a `15`,
demonstrando que o banco havia recebido a atualização mesmo com o cache
desatualizado.

### Impacto no desenvolvimento

Esses testes ampliaram a investigação sobre a consistência dos
repositórios, demonstrando que o problema não estava restrito às
operações de exclusão.

A identificação das falhas de atualização mostrou que uma operação pode
ser concluída corretamente no banco de dados sem que todas as instâncias
mantidas pelo repositório sejam atualizadas.

Os registros dos BUG-005 e BUG-006 permitiram documentar separadamente o
mesmo tipo de falha em duas entidades diferentes, facilitando a análise
dos responsáveis pelo desenvolvimento.

### Principais aprendizados

Aprofundei meus conhecimentos sobre sincronização de dados, referências
de objetos e testes de persistência.

Também aprendi a construir testes que verificam não apenas se uma
operação foi executada, mas se seus efeitos foram refletidos em todos os
pontos relevantes do sistema.

Essa investigação reforçou a importância de considerar o cache como
parte do comportamento do repositório, e não apenas como um detalhe
interno de implementação.

------------------------------------------------------------------------

## 4. Análise de comportamentos e documentação de observações

### Contribuição

Além dos bugs identificados, desenvolvi testes para investigar
comportamentos do `PlayerRepository` que ainda dependiam de uma
definição mais clara dos requisitos do projeto.

Esses comportamentos foram registrados como observações, evitando
classificá-los prematuramente como falhas.

As duas observações documentadas foram:

**OBS-001 --- Comportamento no cadastro e atualização de jogadores com
dados inválidos**

Foram realizados testes envolvendo:

-   Cadastro de jogador com referência `null`.
-   Cadastro de jogador sem nome definido.
-   Cadastro com nome vazio (`""`).
-   Cadastro com nome composto apenas por espaços (`"   "`).
-   Atualização do nome para uma string vazia.
-   Atualização do nome para `null`.

Os testes demonstraram que o cadastro de um jogador nulo resulta em uma
`SQLException`, cuja mensagem é exibida no console, e o método retorna
`null`. Também foi observado que jogadores sem nome, com nome vazio ou
com espaços podem ser cadastrados, e que o nome pode ser atualizado para
uma string vazia ou `null`.

Esses comportamentos foram registrados como pendentes de definição dos
requisitos, pois ainda era necessário confirmar quais validações
deveriam ser obrigatórias.

**OBS-002 --- Duplicação de instâncias de jogadores no cache**

Foram investigadas consultas repetidas ao mesmo jogador por meio de
`loadFromId()` e consultas realizadas após `loadAll()`.

Os testes demonstraram que consultas repetidas pelo mesmo ID podem
adicionar novas instâncias do mesmo jogador ao cache. Em um dos
cenários, foram encontradas três instâncias do mesmo registro após duas
consultas individuais. Em outro, a quantidade de instâncias passou de
uma para duas após executar `loadFromId()` depois de `loadAll()`.

A observação foi registrada para confirmar com os desenvolvedores se o
cache deveria reutilizar uma única instância de cada jogador.

### Impacto no desenvolvimento

A documentação das observações ajudou a separar problemas comprovados de
comportamentos cuja classificação dependia das regras esperadas para o
sistema.

Isso evita que decisões de implementação sejam tomadas com base em
suposições sobre requisitos que ainda não foram definidos.

Os testes também ampliaram a cobertura de situações envolvendo dados
inválidos, consultas repetidas e gerenciamento do cache do jogador.

### Principais aprendizados

Aprendi a diferenciar um comportamento inesperado de um bug confirmado.
Um teste pode demonstrar que determinada operação é permitida pelo
código, mas isso não significa necessariamente que ela esteja incorreta:
é preciso conhecer o comportamento esperado pelo projeto.

Também aprofundei meus conhecimentos sobre validação de dados,
tratamento de exceções e gerenciamento de objetos carregados em memória.

------------------------------------------------------------------------

## 5. Contribuições registradas no repositório

As principais contribuições de documentação e organização foram enviadas
para a branch `Develop` do repositório do grupo.

Os commits relacionados ao trabalho de QA foram:

  -----------------------------------------------------------------------
  Data                    Commit                  Conteúdo
  ----------------------- ----------------------- -----------------------
  19/11/2026              `adiciona pasta QA`     Criação e inclusão da
                                                  pasta QA, juntamente
                                                  com os relatórios
                                                  BUG-001 e BUG-002.

  20/11/2026              `BUG-003`               Registro da falha de
                                                  remoção de jogador do
                                                  cache.

  21/11/2026              `BUG-004`               Registro da falha de
                                                  remoção de monstro do
                                                  cache.

  23/11/2026              `BUG-005`               Registro da falha de
                                                  atualização de
                                                  instâncias de monstros
                                                  no cache.

  24/11/2026              `BUG-006`               Registro da falha de
                                                  atualização de
                                                  instâncias de jogadores
                                                  no cache.

  25/11/2026              `OBS-001 e OBS-002`     Registro conjunto das
                                                  observações sobre
                                                  validação de dados e
                                                  duplicação de
                                                  instâncias no cache.
  -----------------------------------------------------------------------

**Total:** 6 commits relacionados à organização e documentação das
atividades de QA.

O histórico pode ser consultado em: [Commits da branch
Develop](https://github.com/POO-EC-2026-2/grupo3/commits/Develop/).

------------------------------------------------------------------------

## 6. Considerações gerais

### Principais aprendizados

Durante o desenvolvimento das atividades de QA, aprofundei meus
conhecimentos sobre testes automatizados em Java, persistência de dados,
funcionamento de repositórios e sincronização entre banco de dados e
cache.

Também desenvolvi habilidades relacionadas à investigação de falhas,
criação de cenários de reprodução, documentação técnica e organização de
materiais em um repositório colaborativo.

Um dos principais aprendizados foi compreender que a qualidade de um
sistema não depende apenas de suas funcionalidades principais
funcionarem. É necessário verificar também situações menos comuns, como
operações com instâncias diferentes de uma mesma entidade, dados
inválidos, consultas repetidas e atualização de objetos mantidos em
memória.

Outro ponto importante foi aprender a documentar os resultados de forma
que os demais integrantes da equipe consigam compreender o problema e
reproduzi-lo.

### Trabalhos futuros

Entre as atividades que podem ser continuadas nas próximas etapas estão:

-   Acompanhar a correção dos problemas registrados como aguardando
    correção.
-   Reexecutar os testes após as alterações realizadas pelos
    desenvolvedores.
-   Ampliar a cobertura dos testes automatizados para outros
    repositórios e funcionalidades.
-   Confirmar os requisitos relacionados às observações OBS-001 e
    OBS-002.
-   Desenvolver novos testes de integração e regressão para verificar se
    as correções não introduziram outras falhas.

### Conclusão

As atividades realizadas contribuíram para a organização do processo de
QA e para a identificação de problemas importantes na persistência e no
gerenciamento de dados do projeto.

Além de documentar seis bugs e duas observações, desenvolvi casos de
teste e evidências que permitiram investigar os comportamentos
encontrados. Dessa forma, minha contribuição ajudou a equipe a
compreender melhor as falhas existentes e forneceu uma base para validar
as correções e melhorar a confiabilidade do sistema.
