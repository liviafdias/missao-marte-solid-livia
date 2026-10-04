package solidexercicio10.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import solidexercicio10.model.Passageiro;

/**
 * Resultado de um turno: os eventos na ordem em que aconteceram e os
 * dados de que a apresentação precisa para montar as mensagens.
 */
public class GameResult {
    private final List<Game> eventos = new ArrayList<>();
    private Passageiro passageiroEmbarcado;
    private int vidasRestantes;

    public void adicionar(Game e) {
        eventos.add(e);
    }

    public List<Game> getEventos() {
        return Collections.unmodifiableList(eventos);
    }

    /** Passageiro embarcado neste turno, ou {@code null}. */
    public Passageiro getPassageiroEmbarcado() {
        return passageiroEmbarcado;
    }

    /** Vidas da nave ao final do turno (usado na mensagem de colisão). */
    public int getVidasRestantes() {
        return vidasRestantes;
    }

    void registrarEmbarque(Passageiro p) {
        this.passageiroEmbarcado = p;
    }

    void registrarVidas(int vidas) {
        this.vidasRestantes = vidas;
    }
}
