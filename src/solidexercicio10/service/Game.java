package solidexercicio10.service;

/**
 * Eventos que podem acontecer em um turno da partida.
 *
 * <p>O serviço só informa <i>o que</i> aconteceu; o texto exibido ao
 * jogador é responsabilidade de {@code ConsoleDisplay}.</p>
 */
public enum Game {
    PASSAGEIRO_EMBARCADO,
    SEM_PASSAGEIRO,
    NAVE_CHEIA,
    COLISAO,
    NAVE_DESTRUIDA,
    COMBUSTIVEL_ESGOTADO,
    RETORNE_A_PLATAFORMA,
    MISSAO_CUMPRIDA
}
