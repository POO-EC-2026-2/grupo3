# Relatório de Contribuições Individuais — Etapa 2

**Discente:** Felipe Veloso de Oliveira

**Matrícula:** 202604044

---

## 1. Testes e validação do Front-end

### Contribuição

Na segunda etapa do projeto, realizei testes no Front-end com o objetivo de verificar o funcionamento das funcionalidades implementadas e identificar possíveis falhas.

Durante os testes realizados, não encontrei problemas que justificassem a abertura de novos relatórios de bugs. Por esse motivo, não foram adicionados novos casos de falha, relatórios de bugs ou observações à documentação de QA nesta etapa.

### Impacto no desenvolvimento

A execução dos testes permitiu verificar o comportamento do Front-end e contribuiu para a validação das funcionalidades desenvolvidas. Mesmo sem a identificação de novas falhas, os testes foram importantes para avaliar o funcionamento da aplicação.

---

## 2. Ajuste de compatibilidade gráfica utilizando ANGLE

### Contribuição

Realizei uma alteração na configuração do projeto para contornar um problema de compatibilidade gráfica com OpenGL que impedia a execução do jogo no meu computador.

A solução consistiu em habilitar a emulação OpenGL por meio do ANGLE no arquivo `lwjgl3/src/main/java/com/dgcrawler/lwjgl3/Lwjgl3Launcher.java`.

Para isso, removi os caracteres de comentário da seguinte linha:

```java
configuration.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.ANGLE_GLES20, 0, 0);
```

Também habilitei a dependência correspondente no arquivo `lwjgl3/build.gradle`, removendo os caracteres de comentário da seguinte linha:

```gradle
implementation "com.badlogicgames.gdx:gdx-lwjgl3-angle:$gdxVersion"
```

Após as alterações, executei novamente o projeto pelo terminal utilizando o comando:

```powershell
.\gradlew.bat lwjgl3:run
```

O ANGLE atua como uma camada de compatibilidade gráfica, permitindo contornar determinadas limitações de drivers e ambientes na utilização do OpenGL.

### Impacto no desenvolvimento

A alteração permitiu executar o jogo no meu ambiente de desenvolvimento, contornando o problema de compatibilidade gráfica encontrado.

Também documentei os arquivos que precisam ser modificados e os passos necessários para habilitar essa alternativa em computadores que apresentem problemas semelhantes.

### Principais aprendizados

Aprendi a identificar uma dificuldade de execução relacionada ao ambiente gráfico e a realizar ajustes na configuração do LibGDX e do Gradle para utilizar uma alternativa de compatibilidade.

Também compreendi a importância de documentar alterações de ambiente, pois problemas de execução podem variar conforme o hardware e os drivers utilizados por cada integrante da equipe.

---

## 3. Considerações gerais

Na segunda etapa, minha contribuição concentrou-se na validação do Front-end e na resolução de um problema de compatibilidade gráfica que afetava a execução do jogo no meu computador.

Embora os testes realizados no Front-end não tenham identificado novas falhas que exigissem documentação adicional de QA, eles fizeram parte da verificação do projeto.

A configuração do ANGLE, por sua vez, permitiu contornar uma limitação do meu ambiente e registrar um procedimento que pode auxiliar outros integrantes que encontrem o mesmo tipo de problema.

Como trabalho futuro, permanece importante continuar executando testes conforme novas funcionalidades forem integradas e verificar a aplicação em diferentes ambientes, considerando possíveis diferenças de hardware e drivers gráficos.