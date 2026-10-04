# Missão Marte Unifor — Refatoração SOLID

Atividade **Refatoração de Código aplicando Princípios SOLID** 
- **Aluno(a):** Lívia Farias Dias


O jogo de console **Missão Marte Unifor** (Exercício 10) foi refatorado aplicando SRP, OCP, LSP, ISP e DIP, **mantendo o comportamento do jogo original**. As duas versões ficam no repositório para comparação.

| Caminho | Conteúdo |
|---|---|
| `src/exercicio10/` | Código inicial, **preservado sem alterações** |
| `src/solidexercicio10/` | Versão refatorada |
| `test/solidexercicio10/` | Testes automatizados (só JDK, sem bibliotecas externas) |
| `docs/uml/` | Diagramas UML: fonte PlantUML (`.puml`) e imagem (`.png`) |
| `docs/testes/` | Evidências dos testes |
| [`REVISAO-SOLID.md`](REVISAO-SOLID.md) | Revisão crítica |
| [`decisoes-e-mudancas.md`](decisoes-e-mudancas.md) | Decisões de projeto, mudanças de comportamento e limitações em detalhe |

---

## Como compilar e executar

Requisito: JDK 11 ou superior. Execute os comandos na raiz do repositório.

### Windows (PowerShell)

```powershell
chcp 65001   # para acentos e emojis aparecerem corretamente no console
New-Item -ItemType Directory -Force -Path out | Out-Null

# Versão original
javac -encoding UTF-8 -d out src/exercicio10/*.java
java -cp out exercicio10.Main

# Versão refatorada
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src/solidexercicio10 | ForEach-Object FullName)
java -cp out solidexercicio10.Main

# Testes automatizados
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src/solidexercicio10, test | ForEach-Object FullName)
java -cp out solidexercicio10.TestesAutomatizados
```

### Linux / macOS / Git Bash

```bash
# Versão original
javac -encoding UTF-8 -d out src/exercicio10/*.java && java -cp out exercicio10.Main

# Versão refatorada
javac -encoding UTF-8 -d out $(find src/solidexercicio10 -name '*.java') && java -cp out solidexercicio10.Main

# Testes automatizados
javac -encoding UTF-8 -d out $(find src/solidexercicio10 test -name '*.java') && java -cp out solidexercicio10.TestesAutomatizados
```

**Como jogar:** `w` `a` `s` `d` movem a nave, `c` embarca o passageiro da posição atual e `q` abandona a missão. Para vencer, resgate todos os passageiros e volte à plataforma `L` em (0,0).

---

## Requisitos funcionais

Todos foram verificados nas duas versões (detalhes em [Testes realizados](#testes-realizados)).

| Requisito | Onde fica na versão refatorada | Verificação |
|---|---|---|
| Iniciar uma nova missão pelo menu | `GameController.executar` | Partida completa pelo console |
| Escolher piloto, dificuldade e tamanho do mapa | `ConsoleInput` + `MissionGenerator` | Entradas válidas e inválidas; teste das 3 dificuldades |
| Movimentar a nave e embarcar passageiros | `GameSession.moverNave` / `embarcarPassageiro` | Testes de limites, embarque e nave cheia |
| Detectar colisões e encerramento da missão | `GameSession` (vidas, combustível, vitória, `q`) | Testes de colisão, combustível e vitória |
| Exibir estatísticas ao final | `ConsoleDisplay.exibirEstatisticas` | Saída idêntica à do original |
| Consultar o ranking | `RankingService.listarTop` | Opção 2 do menu, nas duas versões |
| Resetar o ranking | `RankingService.resetar` (com confirmação) | Reset cancelado e confirmado |
| Persistir as pontuações | `JsonRankingRepository` | Teste lê e regrava um arquivo do original |
| Compilar e executar sem erros | — | `javac -Xlint:all`: sem erros e sem avisos |

---

## Estrutura da versão refatorada

```text
src/solidexercicio10/
├── Main.java                         ponto de entrada; cria e conecta os objetos
├── presentation/
│   ├── GameController.java           fluxo do menu e da partida
│   ├── ConsoleInput.java             leitura do teclado (única classe que lê do Scanner)
│   ├── ConsoleDisplay.java           mensagens, estatísticas e ranking
│   └── MapRenderer.java              desenho do mapa
├── service/
│   ├── GameSession.java              regras da partida (sem entrada/saída)
│   ├── GameResult.java               resultado de um turno
│   ├── Game.java                     eventos de um turno (enum)
│   ├── MissionGenerator.java         criação da missão e dos passageiros
│   └── RankingService.java           regras do ranking (Top 5, recorde)
├── repository/
│   ├── RankingRepository.java        contrato de persistência
│   ├── JsonRankingRepository.java    ranking em arquivo JSON
│   └── MemoryRankingRepository.java  ranking em memória (usado nos testes)
└── model/
    ├── Coordinates.java, Move.java                       interfaces
    ├── MapGrid.java                                      base abstrata dos elementos do mapa
    ├── Passageiro.java (abstrata), Professor.java, Engenheiro.java, Astronauta.java
    ├── Nave.java, Asteroide.java, Inimigo.java, Missao.java
    ├── MapLimits.java, Direction.java, Dificuldade.java
    └── Ranking.java
```

Direção das dependências: `main → presentation → service → model` e `service → repository (só a interface) → model`. O pacote `model` não depende de nenhum outro.

---

## Alterações realizadas

O `Main` original (cerca de 500 linhas) concentrava menu, leitura do teclado, mensagens, mapa, regras, criação da missão, regras do ranking e leitura/gravação de JSON. Cada responsabilidade foi para uma classe:

| No original | Na versão refatorada |
|---|---|
| Laço do menu e fluxo de `jogarPartida` | `GameController` |
| `lerLinha`, `lerDificuldade`, `lerTamanhoMapa`, confirmação do reset | `ConsoleInput` |
| `exibirMenu`, `exibirEstatisticas`, `exibirRankingCompleto` e demais mensagens | `ConsoleDisplay` |
| `desenharMapa` | `MapRenderer` |
| Regras de pontos, colisão, combustível e vitória | `GameSession` |
| `criarNovaMissao`, `criarPassageiroPolimorfico` | `MissionGenerator` |
| `isTopScore` e filtro do Top 5 | `RankingService` |
| `loadRanking`, `saveRanking`, `parseRankingJson` | `JsonRankingRepository` |
| `posicaoOcupada` e a classe interna `RankingEntry` | `Missao.posicaoOcupada` e `model.Ranking` |
| `minX, maxX, minY, maxY` repetidos em várias assinaturas | `MapLimits` |
| Teclas `'w'`, `'a'`, `'s'`, `'d'` dentro de `Nave` | `Direction` (enum); a tradução da tecla fica em `ConsoleInput` |
| `switch` de dificuldade espalhados no `Main` | Parâmetros dentro do enum `Dificuldade` |
| `instanceof` para escolher o símbolo do mapa | `getSimbolo()` em cada elemento |

---

## Decisões de projeto

| Princípio | Onde | Decisão |
|---|---|---|
| **SRP** | `GameSession`, `ConsoleDisplay`, `JsonRankingRepository` | Regras, apresentação e persistência em classes separadas. `GameSession` não usa `Scanner` nem `System.out`; devolve um `GameResult` com os eventos do turno, e a apresentação decide o texto. |
| **OCP** | `Passageiro`, `MapGrid.getSimbolo()`, `Dificuldade` | Novo tipo de passageiro = nova subclasse: o mapa, a nave e a pontuação funcionam sem alteração. Nova dificuldade = nova constante do enum, sem editar `switch`. |
| **LSP** | `Passageiro` (abstrata) e subclasses; interface `Move` | Toda subclasse de `Passageiro` define pontos e símbolo e funciona onde `Passageiro` é esperado. `Nave` e `Inimigo` cumprem o mesmo contrato de `Move`: andar uma casa sem sair do mapa. |
| **ISP** | `Coordinates`, `Move`, `RankingRepository` | Interfaces pequenas e totalmente usadas: a colisão depende só de "ter X e Y"; o repositório tem só `carregar`, `salvar` e `limpar`. |
| **DIP** | `RankingService` → `RankingRepository`; `Main` | O serviço conhece só a interface; apenas o `Main` cria `JsonRankingRepository`. Os testes usam `MemoryRankingRepository` sem mudar o serviço. |

### Onde esta versão difere do tutorial

O enunciado diz que a estrutura sugerida não é obrigatória. As diferenças, e o motivo de cada uma:

- **O laço do menu fica em `presentation.GameController`, não em `service`.** Assim o serviço não depende de console e pode ser testado sem teclado.
- **O registro do ranking (`Ranking`) fica em `model`, não em `repository`.** Assim o domínio não depende de outros pacotes.
- **Foi seguido o comportamento do jogo original, não o da implementação de referência do tutorial.** O tutorial altera os pontos dos passageiros, as quantidades por dificuldade, o movimento dos inimigos (que podem sair do mapa), o formato do ranking e a confirmação do reset. A comparação ponto a ponto está em [`REVISAO-SOLID.md`](REVISAO-SOLID.md#4-decisões-com-as-quais-não-concordo).
- **Alguns nomes mudaram em relação ao enunciado:** `EntidadeMapa` → `MapGrid`, `Posicionavel` → `Coordinates`, `Movel` → `Move`.

As decisões detalhadas, no formato Local / Princípio / Observação / Impacto / Proposta / Prioridade, estão em [`decisoes-e-mudancas.md`](decisoes-e-mudancas.md).

### Mudanças intencionais de comportamento

1. O banner mostra `VERSÃO 10.0 (SOLID)`, para distinguir as versões.
2. O ranking é salvo em `ranking-solid.json` (mesmo formato JSON do original), para as duas versões não sobrescreverem o ranking uma da outra.
3. A data do ranking usa `DateTimeFormatter`. O original usava `toString().substring(0, 19)`, que lança exceção quando o horário cai exatamente em um segundo zero.
4. "Pressione Enter para decolar!" não quebra mais se a entrada terminar.
5. Se a gravação do ranking falhar, aparece só o erro. O original também mostrava "Parabéns! Você entrou para o Top 5" sem ter salvo.
6. Foi removido código sem uso: `Nave.moveUp/moveDown/moveLeft/moveRight` e a pontuação padrão de `Passageiro`.

---

## Testes realizados

| Teste | Resultado |
|---|---|
| Compilação das duas versões com `javac -Xlint:all` | Sem erros e sem avisos |
| `TestesAutomatizados`: regras, LSP, limites, colisão, vitória, combustível, geração de missão, ranking com repositório em memória, compatibilidade do JSON com o original | 60 verificações, 0 falhas |
| Partida completa jogada pelo console nas duas versões: resgate, vitória, ranking, reset cancelado e confirmado, opção inválida, saída | Vitória e fluxo completo nas duas |
| Mesma entrada nas duas versões, comparando a saída | Idênticas, exceto o banner e as posições aleatórias do mapa |

Evidências em [`docs/testes/`](docs/testes/). A lista completa do que cada teste cobre está na seção 5 de [`REVISAO-SOLID.md`](REVISAO-SOLID.md#5-testes-realizados-e-resultados).

---

## Limitações que permanecem

- **Mapa pequeno demais trava o jogo** (herdado do original). Com tamanho 1 em Médio ou Difícil não há casas livres para todos os elementos, e o sorteio de posições não termina.
- `GameController` cria o `Random` da partida diretamente, então o movimento dos inimigos não pode ser reproduzido em testes ponta a ponta.
- O JSON do ranking é lido por um parser feito à mão (herdado do original). Um nome de piloto com vírgula ou chave quebra a leitura.
- `Missao` devolve suas listas internas, que podem ser alteradas por quem as recebe.
- Um novo tipo de passageiro ainda exige uma linha no `switch` de `MissionGenerator`.
- No console do Windows, acentos e emojis podem aparecer errados sem `chcp 65001`.

Propostas e prioridades estão em [`REVISAO-SOLID.md`](REVISAO-SOLID.md#6-prioridades).

---

## Diagramas UML

As fontes PlantUML estão em `docs/uml/*.puml`. Para regenerar as imagens: `java -jar plantuml.jar -charset UTF-8 docs/uml/*.puml`.

### Diagrama de classes do domínio (`solidexercicio10.model`)

Fonte: [`docs/uml/diagrama-classes-model.puml`](docs/uml/diagrama-classes-model.puml)

O diagrama mostra:

- as entidades do jogo e as interfaces `Coordinates` e `Move`;
- a hierarquia `MapGrid` → `Passageiro` → `Professor`/`Engenheiro`/`Astronauta`;
- as composições de `Missao`: uma `Nave`, um `MapLimits` e listas de passageiros, asteroides e inimigos;
- a agregação dos passageiros a bordo da `Nave`;
- os enums `Direction` e `Dificuldade`.

Notas no diagrama indicam onde aparecem OCP, LSP e ISP. Correspondência com os nomes do enunciado: `EntidadeMapa` → `MapGrid`, `Posicionavel` → `Coordinates`, `Movel` → `Move`.

![Diagrama de classes do domínio](docs/uml/diagrama-classes-model.png)

### Diagrama de pacotes

Fonte: [`docs/uml/diagrama-pacotes.puml`](docs/uml/diagrama-pacotes.puml)

Mostra os cinco pacotes e a direção das dependências. O pacote `service` depende só do contrato `RankingRepository`, e apenas o `Main` conhece `JsonRankingRepository`.

![Diagrama de pacotes](docs/uml/diagrama-pacotes.png)

### Diagrama de classes da arquitetura (todas as camadas)

Fonte: [`docs/uml/diagrama-classes-arquitetura.puml`](docs/uml/diagrama-classes-arquitetura.puml)

Mostra atributos, métodos e relações de todas as classes de `presentation`, `service` e `repository`, com o `model` resumido. É complementar aos dois diagramas obrigatórios.

![Diagrama de classes da arquitetura](docs/uml/diagrama-classes-arquitetura.png)
