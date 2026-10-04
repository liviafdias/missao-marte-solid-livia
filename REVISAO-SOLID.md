# Revisão crítica SOLID — Missão Marte Unifor

Revisão da versão refatorada (`src/solidexercicio10`), feita como uma revisão de código. A comparação é com o original (`src/exercicio10`) e com a solução proposta no tutorial (`src/README.md` do repositório base).

**Resumo:** a refatoração separa os oito motivos de mudança que estavam concentrados no `Main` original (seção 7) e preserva o comportamento do jogo. A revisão encontrou:

- **1** problema de prioridade **alta**, herdado do original;
- **4** de prioridade **média**;
- **8** de prioridade **baixa**;
- **13** pontos em que a implementação de referência do tutorial diverge do jogo original.

Cada observação segue o formato pedido no enunciado. Observações que confirmam uma decisão, sem nada a mudar, aparecem com "Prioridade: —".

---

## 1. Observações por princípio

### SRP — Responsabilidade Única

```text
Local: GameSession (service) e ConsoleDisplay (presentation)
Princípio relacionado: SRP
Observação: No original, Main.jogarPartida misturava regras, leitura do teclado e impressão. Agora GameSession aplica as regras e devolve um GameResult com os eventos do turno (enum Game), e ConsoleDisplay transforma cada evento em texto. GameSession não usa Scanner nem System.out.
Impacto para manutenção, testes ou evolução: As regras são testadas sem simular teclado: vitória, colisão, combustível e embarque estão em TestesAutomatizados. Mudar um texto não toca na regra, e vice-versa.
Proposta: Manter.
Prioridade: —
```

```text
Local: GameController.jogarPartida (presentation)
Princípio relacionado: SRP
Observação: É o ponto que ainda coordena entrada, sessão e saída (cerca de 40 linhas). Não contém regras: só chama ConsoleInput, GameSession, ConsoleDisplay e MapRenderer.
Impacto para manutenção, testes ou evolução: Só muda se o fluxo de telas mudar. Dividir mais criaria classes sem benefício claro para um jogo deste tamanho.
Proposta: Manter como está.
Prioridade: baixa
```

### OCP — Aberto/Fechado

```text
Local: MapGrid.getSimbolo(), Passageiro.getPontuacao(), MapRenderer, GameSession
Princípio relacionado: OCP
Observação: O original escolhia o símbolo do mapa com instanceof Engenheiro / instanceof Astronauta. Agora cada elemento informa o próprio símbolo e a própria pontuação.
Impacto para manutenção, testes ou evolução: Um novo tipo de passageiro aparece no mapa e soma pontos sem alterar MapRenderer, Missao, Nave ou GameSession.
Proposta: Manter.
Prioridade: —
```

```text
Local: MissionGenerator.criarPassageiro
Princípio relacionado: OCP
Observação: Um novo tipo de passageiro ainda exige editar o switch da fábrica. Este é o único lugar que instancia tipos concretos; o resto do sistema não muda.
Impacto para manutenção, testes ou evolução: A mudança fica concentrada em um lugar conhecido, o que é aceitável para três tipos.
Proposta: Se os tipos crescerem, registrar "fabricantes" de passageiro configurados no Main.
Prioridade: baixa
```

```text
Local: Dificuldade (enum, model)
Princípio relacionado: OCP
Observação: Pontuação inicial e quantidades de passageiros, asteroides e inimigos estavam em dois switch/if do Main original. Agora cada constante carrega os próprios parâmetros.
Impacto para manutenção, testes ou evolução: Uma nova dificuldade é uma nova constante, sem editar nenhum switch.
Proposta: Manter.
Prioridade: —
```

### LSP — Substituição de Liskov

```text
Local: Passageiro (abstrata) e subclasses Professor, Engenheiro, Astronauta
Princípio relacionado: LSP
Observação: Passageiro deixou de ser concreta com pontuação padrão 10, que nenhum passageiro usava. Cada subclasse define pontuação e símbolo, não altera nome nem posição, e é usada só como Passageiro em Missao, Nave e MapRenderer.
Impacto para manutenção, testes ou evolução: Qualquer subclasse funciona onde Passageiro é esperado. O teste de LSP confirma pontos (10 + 15 + 20 = 45) e símbolos (P, E, T) de uma lista mista.
Proposta: Manter.
Prioridade: —
```

```text
Local: Nave.mover e Inimigo.mover (interface Move)
Princípio relacionado: LSP
Observação: As duas implementações cumprem o mesmo contrato: andar uma casa sem sair do mapa. O teste move um inimigo 10.000 vezes e ele nunca sai. Porém as duas repetem o mesmo código.
Impacto para manutenção, testes ou evolução: Uma correção na regra de limite precisa ser feita em dois lugares.
Proposta: Mover a lógica para um método protegido em MapGrid, chamado pelas duas classes.
Prioridade: baixa
```

### ISP — Segregação de Interfaces

```text
Local: Coordinates, Move, RankingRepository
Princípio relacionado: ISP
Observação: As três interfaces têm de 1 a 3 métodos, e todos são usados por quem depende delas. No original, Asteroide.colideCom(Nave) dependia da classe Nave inteira; agora MapGrid.colideCom(Coordinates) depende só de "algo que tem X e Y".
Impacto para manutenção, testes ou evolução: Nenhum cliente depende de método que não usa, e qualquer elemento do mapa pode colidir com qualquer outro.
Proposta: Manter.
Prioridade: —
```

```text
Local: ConsoleDisplay.exibirStatus(GameSession) e exibirEstatisticas(GameSession, ...)
Princípio relacionado: ISP
Observação: A apresentação recebe a GameSession inteira, inclusive os métodos que alteram a partida (moverNave, embarcarPassageiro, abortar), mas só precisa ler pontuação, movimentos, tempo e missão.
Impacto para manutenção, testes ou evolução: A tela poderia, por engano, alterar o estado da partida. Para testar a exibição, é preciso montar uma sessão completa.
Proposta: Passar só os valores necessários ou uma interface somente leitura (por exemplo, ResumoPartida). Hoje há um único cliente, então a mudança é opcional.
Prioridade: baixa
```

### DIP — Inversão de Dependência

```text
Local: RankingService → RankingRepository; Main
Princípio relacionado: DIP
Observação: RankingService recebe a interface pelo construtor, e só o Main cria JsonRankingRepository. O pacote service não importa Scanner nem usa System.out.
Impacto para manutenção, testes ou evolução: Os testes do ranking rodam com MemoryRankingRepository, sem arquivo. Trocar JSON por banco de dados exige uma classe nova e uma linha no Main.
Proposta: Manter.
Prioridade: —
```

```text
Local: GameController.jogarPartida (new Random())
Princípio relacionado: DIP
Observação: O controller cria o Random da sessão diretamente, em vez de recebê-lo pelo construtor, como já acontece em MissionGenerator.
Impacto para manutenção, testes ou evolução: O movimento dos inimigos não pode ser reproduzido em um teste ponta a ponta.
Proposta: Injetar um Random (ou um "sorteador") pelo construtor do GameController.
Prioridade: média
```

```text
Local: GameController → ConsoleInput, ConsoleDisplay
Princípio relacionado: DIP
Observação: O controller depende das classes concretas de console.
Impacto para manutenção, testes ou evolução: Uma interface gráfica exigiria alterar o controller.
Proposta: Criar interfaces só se surgir uma segunda interface com o usuário. Hoje seria abstração sem benefício.
Prioridade: baixa
```

---

## 2. Melhorias adicionais

```text
Local: MissionGenerator.posicaoLivreAleatoria
Princípio relacionado: — (robustez; herdado do original)
Observação: Com mapa pequeno demais para todos os elementos (ex.: tamanho 1 em Médio ou Difícil), o sorteio de posições nunca termina e o jogo trava.
Impacto para manutenção, testes ou evolução: Uma entrada aceita pelo próprio jogo congela o programa.
Proposta: Validar a área antes de sortear (avisar e usar o tamanho mínimo) ou sortear entre as casas livres.
Prioridade: alta
```

```text
Local: JsonRankingRepository.deJson
Princípio relacionado: SRP (formato separado do acesso a arquivo)
Observação: O parser de JSON é feito à mão, herdado do original. Um nome de piloto com vírgula ou chave quebra a leitura do ranking.
Impacto para manutenção, testes ou evolução: Um nome digitado pode corromper o ranking inteiro.
Proposta: Validar/escapar o nome ou usar uma biblioteca JSON.
Prioridade: média
```

```text
Local: Missao.getPassageiros(), getAsteroides(), getInimigos()
Princípio relacionado: — (encapsulamento)
Observação: As listas internas são devolvidas diretamente; quem chama pode alterá-las sem passar pela Missao.
Impacto para manutenção, testes ou evolução: O estado da missão pode ser alterado por fora, o que quebra regras como "embarcar só pela Missao".
Proposta: Devolver listas somente leitura, como Nave.getPassageiros() já faz.
Prioridade: média
```

```text
Local: Testes automatizados (test/solidexercicio10)
Princípio relacionado: — (qualidade)
Observação: Os testes usam só o JDK, sem JUnit, para rodar sem dependências externas.
Impacto para manutenção, testes ou evolução: Não há relatórios de IDE nem integração contínua.
Proposta: Migrar para JUnit 5 com Maven ou Gradle.
Prioridade: média
```

```text
Local: repository/MemoryRankingRepository
Princípio relacionado: — (organização do projeto)
Observação: A implementação em memória só é usada pelos testes, mas está junto do código de produção.
Impacto para manutenção, testes ou evolução: Uma classe de teste é entregue dentro do jogo.
Proposta: Movê-la para test/ quando o projeto adotar JUnit.
Prioridade: baixa
```

```text
Local: Laço da partida (GameController)
Princípio relacionado: — (robustez)
Observação: Se a entrada terminar no meio da partida, o comando vazio repete o laço. O original tem o mesmo comportamento.
Impacto para manutenção, testes ou evolução: Só afeta entrada redirecionada de arquivo.
Proposta: Encerrar a partida quando não houver mais entrada.
Prioridade: baixa
```

```text
Local: Execução no console do Windows
Princípio relacionado: —
Observação: Acentos e emojis podem aparecer errados no terminal.
Impacto para manutenção, testes ou evolução: Apenas visual.
Proposta: Executar chcp 65001 antes ou usar -Dstdout.encoding=UTF-8 (documentado no README).
Prioridade: baixa
```

**Primeira melhoria a implementar:** validar o tamanho do mapa (prioridade alta), por ser a única que trava o jogo com uma entrada que o próprio jogo aceita.

---

## 3. Decisões do tutorial com as quais concordo

```text
Local: RankingRepository (interface) e sua implementação
Princípio relacionado: DIP, OCP
Observação: O tutorial isola a persistência atrás de uma interface. A decisão foi mantida.
Impacto para manutenção, testes ou evolução: É a abstração com benefício mais claro do projeto. Permitiu testar o ranking em memória e permitiria trocar o JSON por banco de dados sem mexer no serviço.
Proposta: Manter.
Prioridade: —
```

```text
Local: Main como ponto de entrada e composição; MapRenderer separado
Princípio relacionado: SRP
Observação: O tutorial tira do Main toda a lógica e coloca o desenho do mapa em uma classe própria. A decisão foi mantida.
Impacto para manutenção, testes ou evolução: Mudar o visual do mapa não toca nas regras, e o Main mostra em poucas linhas como o sistema é montado.
Proposta: Manter.
Prioridade: —
```

Também concordo com a hierarquia de entidades com `Passageiro` abstrato e com o enum `Dificuldade` como tipo do domínio.

---

## 4. Decisões com as quais não concordo

A justificativa considera os critérios do enunciado: tamanho do projeto, complexidade introduzida, facilidade de testes e custo de manutenção.

```text
Local: Implementação de referência do tutorial (src/README.md), como um todo
Princípio relacionado: — (preservação do comportamento, requisito da atividade)
Observação: A arquitetura do tutorial é adequada, mas o código de referência muda regras do jogo sem justificativa e introduz um bug: os inimigos podem sair do mapa. A atividade pede que o comportamento seja preservado.
Impacto para manutenção, testes ou evolução: Seguir o tutorial à risca produziria outro jogo, e a comparação antes/depois perderia o sentido. Seguir o original não acrescenta nenhuma complexidade, porque são os mesmos valores, só em lugares diferentes.
Proposta: Seguir o comportamento do original em todos os pontos da tabela abaixo (decisão já aplicada).
Prioridade: —
```

| Ponto | Original (`exercicio10`) | Tutorial | Escolha desta versão |
|---|---|---|---|
| Pontos | Professor 10, Engenheiro 15, Astronauta 20 | Professor 15, Engenheiro 20, Astronauta 10 | Original |
| Tipos gerados | Ciclo de 5, com Astronauta | Ciclo de 3: Astronauta nunca aparece | Original |
| Quantidades e capacidade | F 4/1/1, M 5/2/2, D 5/3/3; capacidade 5 | F 4/2/2, M 5/2/2, D 6/3/3; capacidade = nº de passageiros | Original |
| Inimigos | 1 casa em 4 direções, dentro do mapa | Diagonal, podem ficar parados e **sair do mapa** | Original |
| Comando inválido | Inimigos não se movem | Inimigos se movem | Original |
| Eixo Y | `w` diminui Y; `minY` no topo | `w` aumenta Y; `maxY` no topo | Original |
| Ranking | JSON; só o Top 5 é gravado | Texto separado por `\|` em arquivo `.json`; grava tudo | Original |
| Reset | Pede confirmação | Apaga direto | Original |
| Estatísticas | Mostram recorde e novo recorde | Sem recorde | Original |
| Dificuldade | Aceita e exibe acentos | Sem acentos | Original |
| Mapa | Lista os passageiros abaixo do mapa | Não lista | Original |
| Nomes | — | `RankingService` é, na prática, um repositório | `JsonRankingRepository` (gravação) e `RankingService` (regras) separados |
| Contratos | — | `salvar(nome, pontuacao)` grava dados inventados; `getSimbolo()` existe, mas o mapa compara `getTipo()` com texto | Interface só com métodos usados; mapa usa `getSimbolo()` |

```text
Local: Laço do menu dentro de JogoService (service), com Scanner
Princípio relacionado: DIP, SRP
Observação: No tutorial, o serviço lê o teclado e imprime. Aqui o laço foi para GameController, na camada de apresentação.
Impacto para manutenção, testes ou evolução: O pacote service fica sem dependência de console e pode ser testado sem teclado. O custo é uma classe a mais (GameResult) para levar os eventos até a tela, o que é pequeno para o ganho em testes.
Proposta: Manter a mudança (estrutura diferente da sugerida, permitida pelo enunciado).
Prioridade: —
```

```text
Local: RankingEntry no pacote repository
Princípio relacionado: DIP
Observação: O tutorial coloca o registro do ranking em repository. Aqui ele se chama Ranking e fica em model.
Impacto para manutenção, testes ou evolução: service e repository usam o mesmo tipo, e o model não depende de nenhum outro pacote. Não há custo extra: é a mesma classe em outro pacote.
Proposta: Manter a mudança.
Prioridade: —
```

### Abstrações criadas só para seguir o tutorial?

Nenhuma ficou sem uso. O método `salvar(nome, pontuacao)` da interface do tutorial não é usado pelo jogo e grava valores fictícios, por isso não foi criado. Cada classe nova resolve um problema identificado nesta revisão:

- `MapLimits`: os quatro parâmetros de limite repetidos;
- `Direction`: teclas dentro do modelo;
- `GameResult` e `Game`: regras separadas da impressão;
- `MemoryRankingRepository`: testes sem arquivo.

---

## 5. Testes realizados e resultados

Evidências em [`docs/testes/`](docs/testes/).

| Teste | Como foi feito | Resultado |
|---|---|---|
| Compilação | `javac -Xlint:all` das duas versões | Sem erros e sem avisos |
| Testes automatizados | `test/solidexercicio10/TestesAutomatizados.java` (só JDK) | **60 verificações, 0 falhas** (`testes-automatizados.txt`) |
| Partida completa | Um script jogou as duas versões pelo console com a mesma estratégia (Fácil, mapa 2): resgatou todos, voltou à plataforma, consultou o ranking, cancelou e confirmou o reset, digitou opção inválida e saiu | Vitória e registro no Top 5 nas duas versões (`partida-completa-original.log`, `partida-completa-solid.log`) |
| Comparação — menus | Mesma entrada nas duas versões | Idênticas, exceto a linha do banner (`menu-original.txt`, `menu-solid.txt`) |
| Comparação — entradas inválidas | Nome vazio, dificuldade e tamanho inválidos, comando inválido, `c` sem passageiro, `q` | Idênticas, ignorando as linhas do mapa (posições aleatórias) |
| Comparação — fim de partida | Estatísticas, Top 5, ranking e reset, normalizando nome, data e números | Idênticas |

Os testes automatizados cobrem:

- LSP dos passageiros;
- limites da nave e 10.000 movimentos de inimigo;
- embarque e nave cheia;
- colisão e vidas;
- vitória (pontuação 20 − 1 + 10 − 1 = 28) e combustível (15 movimentos no Difícil);
- `MissionGenerator` nas três dificuldades;
- `RankingService` com `MemoryRankingRepository`: Top 5, ordenação, recorde e reset;
- leitura e regravação byte a byte de um arquivo JSON do original;
- teclas `w/a/s/d` e `Dificuldade`.

**Limitação dos testes:** como os inimigos se movem com um `Random` criado dentro do `GameController`, a partida ponta a ponta não é reproduzível com a mesma semente. A comparação entre versões ignora as posições do mapa (ver melhoria de DIP, prioridade média).

---

## 6. Prioridades

| Prioridade | Itens |
|---|---|
| Alta (1) | Mapa pequeno demais trava o sorteio de posições |
| Média (4) | Injetar `Random` no `GameController`; parser de JSON frágil; listas internas de `Missao` expostas; migrar testes para JUnit |
| Baixa (8) | Dividir `GameController`; `switch` de `MissionGenerator`; código repetido de `mover`; `ConsoleDisplay` recebe a `GameSession` inteira; `MemoryRankingRepository` em `src`; interfaces de console; fim de entrada no laço; acentos no Windows |

---

## 7. Respostas às perguntas orientadoras

**Quais motivos diferentes faziam a classe original mudar?** Eram oito, todos no `Main`. Cada um foi para uma classe:

| Motivo de mudança | Classe que assumiu |
|---|---|
| Menu e fluxo de telas | `GameController` |
| Leitura do teclado | `ConsoleInput` |
| Textos e mensagens | `ConsoleDisplay` |
| Desenho do mapa | `MapRenderer` |
| Regras da partida | `GameSession` |
| Criação da missão | `MissionGenerator` |
| Regras do ranking | `RankingService` |
| Formato e arquivo do ranking | `JsonRankingRepository` |

**O que seria necessário alterar para trocar o arquivo de ranking por um banco de dados ou por uma implementação em memória?** Criar uma classe que implemente `RankingRepository` e trocar uma linha no `Main`. A versão em memória já existe (`MemoryRankingRepository`) e é usada nos testes.

**Como adicionar um novo tipo de passageiro sem modificar a lógica principal?** Criar uma subclasse de `Passageiro` com `getPontuacao()` e `getSimbolo()` e incluí-la no sorteio de `MissionGenerator.criarPassageiro`. Mapa, nave, pontuação e regras não mudam.

**As subclasses de `Passageiro` respeitam o contrato da classe base?** Sim. Só definem pontuação e símbolo, não alteram nome nem posição e não lançam exceções inesperadas. O teste de LSP usa as três em uma lista do tipo `Passageiro`.

**Alguma interface criada possui métodos que seus clientes não utilizam?** Não nas interfaces (`Coordinates`, `Move`, `RankingRepository`). O ponto mais próximo disso é `ConsoleDisplay` receber a `GameSession` inteira (seção 1, ISP, prioridade baixa).

**A arquitetura proposta está adequada ao tamanho do projeto ou introduz complexidade desnecessária?** Está adequada. São 5 pacotes e 28 tipos (classes, interfaces e enums) para um jogo pequeno, mas cada classe tem uma responsabilidade identificável, e a separação permitiu 60 verificações automatizadas que o original não permitia. Interfaces para o console não foram criadas justamente por isso: hoje seriam complexidade sem benefício.

**Qual melhoria você implementaria primeiro?** Validar o tamanho do mapa (prioridade alta), porque é a única falha que trava o jogo com uma entrada que o próprio jogo aceita.
