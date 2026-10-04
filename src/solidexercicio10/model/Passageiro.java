package solidexercicio10.model;

/**
 * Passageiro a ser resgatado na superfície marciana.
 *
 * <p><b>OCP / LSP:</b> classe abstrata. Um novo tipo de passageiro é
 * apenas uma nova subclasse que informa sua pontuação e seu símbolo.
 * Missao, Nave e MapRenderer tratam todos como {@code Passageiro}.</p>
 *
 * <p>No original esta classe era concreta e tinha pontuação padrão 10,
 * valor que nunca era usado porque todo passageiro criado era de uma
 * subclasse.</p>
 */
public abstract class Passageiro extends MapGrid {
    private final String nome;
    private final String tipo;

    protected Passageiro(String nome, String tipo, int x, int y) {
        super(x, y);
        this.nome = nome;
        this.tipo = tipo;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    /** Pontos somados ao embarcar este passageiro. */
    public abstract int getPontuacao();
}
