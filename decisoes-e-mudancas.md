# Missão Marte Unifor — Decisões de projeto e mudanças de comportamento

Material de apoio para o `README.md`, o `REVISAO-SOLID.md` e a apresentação.
A versão original fica preservada em `src/exercicio10`. A versão refatorada fica em `src/solidexercicio10`.

---

## 1. Visão geral da arquitetura

| Pacote | Classe | Responsabilidade | Veio de onde no original |
|---|---|---|---|
| `solidexercicio10` (main) | `Main` | Cria os objetos e conecta as dependências (composition root). | `Main.main` |
| `presentation` | `GameController` | Conduz o menu e o fluxo da partida, sem regras próprias. | Laço de `main` e fluxo de `jogarPartida` |
| | `ConsoleInput` | Toda leitura do teclado; converte w/a/s/d em `Direction`. | `lerLinha`, `lerDificuldade`, `lerTamanhoMapa`, confirmação do reset |
| | `ConsoleDisplay` | Todas as mensagens de texto. | `exibirBoasVindas`, `exibirMenu`, `exibirEstatisticas`, `exibirRankingCompleto` e os `println` de `jogarPartida` |
| | `MapRenderer` | Desenha o mapa. | `desenharMapa` |
| `service` | `GameSession` | Regras da partida: pontos, movimentos, tempo, colisão, combustível, vitória. | Regras de `jogarPartida` |
| | `GameResult` | Resultado de um turno (eventos + dados para as mensagens). | (novo) |
| | `Game` (enum) | Eventos possíveis de um turno. | (novo) |
| | `MissionGenerator` | Cria a missão com posições aleatórias e escolhe os tipos de passageiro. | `criarNovaMissao`, `criarPassageiroPolimorfico` |
| | `RankingService` | Regras do ranking: Top 5, recorde, quando uma pontuação entra. | `isTopScore`, filtro do Top 5 em `jogarPartida` |
| `repository` | `RankingRepository` | Contrato de persistência: `carregar`, `salvar`, `limpar`. | (novo) |
| | `JsonRankingRepository` | Lê e grava o JSON no mesmo formato do original. | `loadRanking`, `saveRanking`, `parseRankingJson` |
| | `MemoryRankingRepository` | Implementação em memória para testes. | (novo) |
| `model` | `Coordinates`, `Move`, `MapGrid`, `Passageiro` e subclasses, `Nave`, `Asteroide`, `Inimigo`, `Missao`, `MapLimits`, `Direction`, `Dificuldade`, `Ranking` | Entidades e regras do domínio. Não dependem de nenhum outro pacote. | Classes do original + `posicaoOcupada` e `RankingEntry` que estavam no `Main` |

Direção das dependências: `main → presentation → service → model`, `service → repository (só a interface) → model`.

---

## 2. Decisões de projeto (por princípio)

```text
Local: Main
Princípio relacionado: SRP, DIP
Observação: O Main original tinha cerca de 500 linhas e mudava por qualquer motivo: menu, regras, mapa, ranking, JSON. Agora só cria os objetos e chama GameController.executar().
Impacto para manutenção, testes ou evolução: Trocar a persistência ou a interface muda só o Main e a classe nova; nenhuma regra é tocada.
Proposta: Manter.
Prioridade: —
```

```text
Local: GameSession (service)
Princípio relacionado: SRP
Observação: As regras da partida ficam separadas da entrada/saída. GameSession não usa Scanner nem System.out; devolve um GameResult com os eventos do turno, e ConsoleDisplay traduz cada evento em texto.
Impacto para manutenção, testes ou evolução: As regras podem ser testadas automaticamente (TestesAutomatizados cobre vitória, colisão, combustível e embarque sem simular teclado).
Proposta: Manter.
Prioridade: —
```

```text
Local: Controlador do jogo em presentation (e não em service)
Princípio relacionado: DIP, SRP
Observação: O tutorial coloca o laço do menu e o Scanner dentro de JogoService. Aqui o laço ficou em GameController, na camada de apresentação. Assim o pacote service não depende de console.
Impacto para manutenção, testes ou evolução: Trocar o console por uma interface gráfica não altera o service.
Proposta: Manter. Estrutura diferente da sugerida pelo tutorial, permitida pelo enunciado.
Prioridade: —
```

```text
Local: Passageiro e subclasses / MapGrid.getSimbolo() / MapRenderer
Princípio relacionado: OCP, LSP
Observação: O original desenhava o mapa com instanceof Engenheiro / instanceof Astronauta. Agora cada elemento informa o próprio símbolo, e Passageiro é abstrata (pontuação obrigatória em cada subclasse).
Impacto para manutenção, testes ou evolução: Um novo tipo de passageiro aparece no mapa e soma pontos sem alterar MapRenderer, Missao, Nave ou GameSession.
Proposta: Manter.
Prioridade: —
```

```text
Local: Dificuldade (enum)
Princípio relacionado: OCP
Observação: Pontuação inicial e quantidades de passageiros, asteroides e inimigos estavam em dois switch/if no Main. Agora cada constante do enum carrega os próprios parâmetros.
Impacto para manutenção, testes ou evolução: Uma nova dificuldade é uma nova constante; nenhum switch precisa ser editado.
Proposta: Manter.
Prioridade: —
```

```text
Local: Interface Move (Nave e Inimigo) + Direction + MapLimits
Princípio relacionado: ISP, LSP
Observação: Um único método, mover(direcao, limites), com uma regra comum: anda uma casa e nunca sai do mapa. No tutorial, Movel.mover(dx, dy) ignora os limites e nem é usado pela Nave. Direction tira as teclas 'w', 'a', 's', 'd' do modelo. MapLimits substitui os quatro parâmetros minX/maxX/minY/maxY, que se repetiam em várias assinaturas.
Impacto para manutenção, testes ou evolução: Contrato pequeno e respeitado por todas as implementações. Menos parâmetros e menos chance de inverter X com Y.
Proposta: Manter.
Prioridade: —
```

```text
Local: Coordinates (interface) e MapGrid.colideCom(Coordinates)
Princípio relacionado: ISP
Observação: No original, Asteroide e Inimigo tinham colideCom(Nave), dependendo da classe Nave inteira. Agora a colisão depende só de "algo que tem X e Y".
Impacto para manutenção, testes ou evolução: Qualquer elemento pode colidir com qualquer outro, sem acoplamento com Nave.
Proposta: Manter.
Prioridade: —
```

```text
Local: RankingService + RankingRepository + JsonRankingRepository
Princípio relacionado: DIP, SRP, ISP
Observação: RankingService depende só da interface. A interface tem três operações, todas usadas. As regras (Top 5, recorde) ficam no serviço, e o repositório só lê e grava.
Impacto para manutenção, testes ou evolução: MemoryRankingRepository permite testar o ranking sem arquivo. Trocar JSON por banco de dados exige só uma nova classe no repository e uma linha no Main.
Proposta: Manter.
Prioridade: —
```

```text
Local: Ranking (antes Main.RankingEntry) no pacote model
Princípio relacionado: DIP
Observação: O tutorial coloca RankingEntry em repository. Aqui o registro fica em model, para que service e repository usem o mesmo tipo e o domínio não dependa de nenhum outro pacote.
Impacto para manutenção, testes ou evolução: Dependências apontam sempre para o model.
Proposta: Manter.
Prioridade: —
```

---

## 3. Comportamentos preservados (verificados)

- Mesmos textos de menu, prompts, mensagens, estatísticas e ranking (só o banner muda).
- Pontos dos passageiros: Professor 10, Engenheiro 15, Astronauta 20.
- Sequência de passageiros: Dr. Silva (P), Eng. Rosa (E), Dr. Lima (P), Eng. Carlos (E), Ast. Maria (T).
- Dificuldades: Fácil 30 pts / 4 passageiros / 1 asteroide / 1 inimigo; Médio 20 / 5 / 2 / 2; Difícil 15 / 5 / 3 / 3. Nave sempre com capacidade 5 e 3 vidas.
- Orientação do mapa: linha `minY` no topo; `w` diminui Y.
- Cada comando de movimento custa 1 ponto e conta 1 movimento, mesmo quando a nave está na borda e não sai do lugar.
- Inimigos andam uma casa por turno em uma de quatro direções sorteadas, sem sair do mapa. A ordem do sorteio é a mesma do original.
- Comando inválido ou vazio não faz os inimigos andarem; `c` sem passageiro faz.
- Ordem do fim de turno: inimigos se movem → colisão → combustível → vitória ou aviso de retorno.
- Vitória exige todos os passageiros a bordo e a nave em (0,0).
- Ranking: grava só se a pontuação for positiva e entrar no Top 5. O recorde exibido é o anterior à partida.
- Reset do ranking pede confirmação (s/sim).
- Arquivo de ranking no mesmo formato JSON do original. O teste automatizado lê um arquivo do original e o regrava byte a byte igual.
- Entradas inválidas: nome vazio vira "Piloto Anônimo", dificuldade desconhecida vira Médio, tamanho inválido vira 5.

---

## 4. Mudanças intencionais de comportamento na versão SOLID

| # | Mudança | Motivo |
|---|---|---|
| 1 | Banner mostra `VERSÃO 10.0 (SOLID)`. | Distinguir as duas versões na apresentação. |
| 2 | Ranking salvo em `ranking-solid.json` (original: `ranking.json`), no mesmo formato. | Rodar as duas versões lado a lado sem uma sobrescrever o ranking da outra. |
| 3 | Data do ranking gerada com `DateTimeFormatter("yyyy-MM-dd HH:mm:ss")`. | O original usava `LocalDateTime.now().toString().substring(0, 19)`. Quando segundos e nanossegundos são zero, `toString()` devolve só `aaaa-mm-ddThh:mm` (16 caracteres) e o `substring` lança exceção. O formato exibido é o mesmo. |
| 4 | "Pressione Enter para decolar!" lê com `lerLinha` em vez de `scanner.nextLine()`. | Evita `NoSuchElementException` se a entrada terminar (ex.: entrada redirecionada). |
| 5 | `MissionGenerator` e `GameSession` usam instâncias diferentes de `Random`. | O controller cria a sessão com `new Random()`. Não há diferença perceptível no jogo; ver melhoria 2 na seção 7. |
| 6 | Se a gravação do ranking falhar, aparece só a mensagem de erro. | O original mostrava o erro e depois "Parabéns! Você entrou para o Top 5" mesmo sem ter salvo. |
| 7 | A opção 2 do menu mostra no máximo 5 registros. | O original mostrava todos os registros do arquivo. Só faz diferença se o arquivo for editado à mão com mais de 5. |
| 8 | Código sem uso removido: `Nave.moveUp/moveDown/moveLeft/moveRight` (ignoravam limites) e a pontuação padrão 10 de `Passageiro` (agora abstrata). | Código morto e um valor padrão que nenhum passageiro usava. |

---

## 5. Onde o tutorial (`src/README.md`) muda o comportamento do jogo

A implementação de referência do tutorial não preserva o jogo original. Esta versão segue o original nos pontos abaixo, que servem para a seção **"Decisões com as quais não concordo"**.

| Ponto | Original (`exercicio10`) | Tutorial | Escolha desta versão |
|---|---|---|---|
| Pontos | Professor 10, Engenheiro 15, Astronauta 20 | Professor 15, Engenheiro 20, Astronauta 10 | Original |
| Tipos gerados | Ciclo de 5 com Astronauta | Ciclo de 3: Astronauta nunca aparece | Original |
| Quantidades | F 4/1/1, M 5/2/2, D 5/3/3; capacidade 5 | F 4/2/2, M 5/2/2, D 6/3/3; capacidade = nº de passageiros | Original |
| Inimigos | 1 casa em 4 direções, dentro do mapa | `Math.random` em X e Y: anda na diagonal, pode ficar parado e **pode sair do mapa** (bug) | Original |
| Comando inválido | Inimigos não se movem | Inimigos se movem | Original |
| Eixo Y | `w` diminui Y; `minY` no topo | `w` aumenta Y; `maxY` no topo | Original |
| Ranking | JSON, só Top 5 é gravado | Texto separado por `\|` dentro de um `.json`; grava todas as partidas | Original (JSON + Top 5) |
| Reset | Pede confirmação | Apaga direto | Original |
| Estatísticas | Mostram recorde / novo recorde | Sem recorde | Original |
| Dificuldade | Aceita "fácil"/"difícil" com acento e exibe com acento | Sem acento | Original |
| Mapa | Lista os passageiros abaixo do mapa | Não lista | Original |
| Nomes | — | `RankingService` é na verdade um repositório; `RankingRepository.salvar(nome, pontuacao)` grava dados inventados (MEDIO, 0, 0) | `JsonRankingRepository` (repositório) e `RankingService` (regras); interface só com operações usadas |
| Símbolos | — | `getSimbolo()` existe mas o renderer compara `getTipo()` com texto; Asteroide devolve "A" mas o mapa mostra "#" | Renderer usa `getSimbolo()` |

### Decisões do tutorial com as quais concordo

- Separar `Main` (composição) da lógica do jogo.
- Criar `RankingRepository` para isolar a persistência (DIP).
- Separar a renderização do mapa (`MapRenderer`).
- Hierarquia `EntidadeMapa` / `Passageiro` abstrato com subclasses (aqui `MapGrid` / `Passageiro`).
- Enum `Dificuldade` como tipo do domínio.

---

## 6. Ajustes feitos no diagrama durante a implementação

Itens que surgiram ao escrever o código; os diagramas já foram atualizados:

- `GameSession`: atributo `fimMillis`, para congelar o tempo no momento da vitória (estatísticas e ranking mostram o mesmo valor).
- `GameResult`: `vidasRestantes` + `getVidasRestantes()` (mensagem de colisão) e os métodos de pacote `registrarEmbarque` / `registrarVidas`.
- `ConsoleInput`: construtor recebendo o `Scanner` e constante `SEM_TECLA` (linha vazia).
- `GameController`: construtor e método `finalizarComVitoria`.
- `Missao`: constante `ORDEM_SORTEIO`, que reproduz a ordem de sorteio do Inimigo original.

---

## 7. Limitações e melhorias identificadas

| # | Local | Princípio | Problema | Proposta | Prioridade |
|---|---|---|---|---|---|
| 1 | `MissionGenerator.posicaoLivreAleatoria` | — (robustez) | Comportamento herdado do original: com mapa pequeno demais para todos os elementos (ex.: tamanho 1 em Médio ou Difícil), o sorteio nunca termina e o jogo trava. | Validar a área antes de sortear (avisar e usar tamanho mínimo) ou sortear entre as casas livres. | Alta |
| 2 | `GameController.jogarPartida` | DIP | Cria `new Random()` diretamente; o comportamento dos inimigos não pode ser reproduzido em testes ponta a ponta. | Injetar um `Random` (ou um "sorteador") pelo construtor, como já é feito em `MissionGenerator`. | Média |
| 3 | `JsonRankingRepository.deJson` | SRP | Parser de JSON feito à mão (herdado do original): um nome com vírgula ou chave quebra a leitura. | Escapar/validar o nome ou usar uma biblioteca JSON. | Média |
| 4 | `Missao.getPassageiros()` e demais listas | Encapsulamento | Devolvem a lista interna; quem chama pode alterá-la sem passar pela `Missao`. | Devolver listas somente leitura (como já faz `Nave.getPassageiros()`). | Média |
| 5 | `MissionGenerator.criarPassageiro` | OCP | Um novo tipo de passageiro ainda exige editar o `switch` da fábrica (o resto do sistema não muda). | Lista/registro de "fabricantes" de passageiro configurada no `Main`. | Baixa |
| 6 | `GameController` | DIP | Depende das classes concretas `ConsoleInput` e `ConsoleDisplay`. | Interfaces só se surgir uma segunda interface (GUI). Hoje seria abstração sem benefício. | Baixa |
| 7 | Laço da partida | — | Se a entrada terminar no meio da partida, o comando vazio repete o laço (mesmo comportamento do original). | Encerrar a partida quando não houver mais entrada. | Baixa |
| 8 | Console do Windows | — | Acentos e emojis podem aparecer errados no terminal. | Executar `chcp 65001` antes ou usar `-Dstdout.encoding=UTF-8`. | Baixa |

---

## 8. Testes realizados e resultados

Evidências em `docs/testes/`.

| Teste | Como | Resultado |
|---|---|---|
| Compilação | `javac -Xlint:all` das duas versões | Sem erros e sem avisos |
| Testes automatizados | `test/solidexercicio10/TestesAutomatizados.java` (só JDK): LSP dos passageiros, limites da nave, 10.000 movimentos de inimigo, embarque e capacidade, colisão e vidas, vitória, combustível, `MissionGenerator` nas 3 dificuldades, `RankingService` com `MemoryRankingRepository`, compatibilidade do JSON com o original, teclas, dificuldade | **60 verificações, 0 falhas** (`testes-automatizados.txt`) |
| Partida completa | Um script jogou as duas versões pelo console com a mesma estratégia (Fácil, mapa 2): resgatou todos, voltou à plataforma, viu o ranking, cancelou e confirmou o reset, opção inválida, sair | Vitória nas duas versões (`partida-completa-original.log` e `partida-completa-solid.log`) |
| Comparação de saída — menus | Mesma entrada nas duas versões: ranking vazio, reset cancelado e confirmado, opção inválida, sair | Saídas idênticas, exceto a linha do banner |
| Comparação de saída — entradas inválidas | Nome vazio, dificuldade inválida, tamanho inválido, comando inválido, `c` sem passageiro, `q` | Idênticas, ignorando as linhas do mapa (posições aleatórias) |
| Comparação de saída — fim de partida | Estatísticas, mensagem de Top 5, ranking, reset (normalizando nome, data e números) | Idênticas |

---

## 9. Diagramas UML

Em `docs/uml/` (fonte PlantUML + PNG):

- `diagrama-classes-model` — entidades do pacote `model`, heranças, interfaces, composições e multiplicidades.
- `diagrama-pacotes` — pacotes e direção das dependências; mostra que `service` depende só do contrato `RankingRepository`.
- `diagrama-classes-arquitetura` — todas as camadas com atributos e métodos.

Para regenerar as imagens: `java -jar plantuml.jar -charset UTF-8 docs/uml/*.puml`.

---

## 10. Como compilar e executar

PowerShell (Windows), na raiz do projeto:

```powershell
chcp 65001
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

Linux / macOS / Git Bash:

```bash
javac -encoding UTF-8 -d out src/exercicio10/*.java && java -cp out exercicio10.Main
javac -encoding UTF-8 -d out $(find src/solidexercicio10 -name '*.java') && java -cp out solidexercicio10.Main
javac -encoding UTF-8 -d out $(find src/solidexercicio10 test -name '*.java') && java -cp out solidexercicio10.TestesAutomatizados
```
