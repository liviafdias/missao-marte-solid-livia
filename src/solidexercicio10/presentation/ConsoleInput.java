package solidexercicio10.presentation;

import java.util.Optional;
import java.util.Scanner;
import solidexercicio10.model.Dificuldade;
import solidexercicio10.model.Direction;

/**
 * Toda a leitura do teclado do jogo. É a única classe que usa {@link Scanner}.
 *
 * <p>Também traduz as teclas w/a/s/d em {@link Direction}, para que o
 * modelo não dependa de detalhes de interface.</p>
 */
public class ConsoleInput {
    /** Valor devolvido por {@link #lerTecla()} quando a linha está vazia. */
    public static final char SEM_TECLA = '\0';

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Mostra o prompt (se houver) e lê uma linha sem espaços nas pontas. */
    public String lerLinha(String prompt, String padrao) {
        if (prompt != null && !prompt.isEmpty()) {
            System.out.print(prompt);
        }
        if (scanner.hasNextLine()) {
            return scanner.nextLine().trim();
        }
        return padrao;
    }

    public String lerNomePiloto() {
        String nome = lerLinha("\nDigite o nome do piloto: ", "Piloto Anônimo");
        return nome.isEmpty() ? "Piloto Anônimo" : nome;
    }

    public Dificuldade lerDificuldade() {
        System.out.print("Escolha a Dificuldade (facil/medio/dificil): ");
        return Dificuldade.deString(lerLinha("", "medio"));
    }

    public int lerTamanhoMapa() {
        try {
            int tamanho = Integer.parseInt(lerLinha("Tamanho do mapa (ex: 5 para mapa de -5 a +5): ", "5"));
            return tamanho > 0 ? tamanho : 5;
        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida, usando tamanho padrão (5).");
            return 5;
        }
    }

    /** Primeira letra do comando, em minúscula, ou {@link #SEM_TECLA}. */
    public char lerTecla() {
        String entrada = lerLinha("Comando (w/s/a/d/c/q): ", "").toLowerCase();
        return entrada.isEmpty() ? SEM_TECLA : entrada.charAt(0);
    }

    /** Converte w/a/s/d em direção; outras teclas não são movimento. */
    public Optional<Direction> paraDirecao(char tecla) {
        switch (tecla) {
            case 'w': return Optional.of(Direction.CIMA);
            case 's': return Optional.of(Direction.BAIXO);
            case 'a': return Optional.of(Direction.ESQUERDA);
            case 'd': return Optional.of(Direction.DIREITA);
            default: return Optional.empty();
        }
    }

    /** Pergunta s/n; aceita "s" ou "sim". */
    public boolean confirmar(String pergunta) {
        System.out.print(pergunta);
        String resposta = lerLinha("", "n").toLowerCase();
        return resposta.equals("s") || resposta.equals("sim");
    }
}
