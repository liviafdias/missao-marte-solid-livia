package solidexercicio10.model;

/**
 * Contrato dos elementos que se movimentam pelo mapa.
 *
 * <p><b>ISP / LSP:</b> um único método. Toda implementação deve mover
 * uma casa na direção informada <i>sem sair dos limites</i>; se o passo
 * sair do mapa, o elemento permanece onde está. {@link Nave} e
 * {@link Inimigo} seguem exatamente essa regra.</p>
 */
public interface Move {
    void mover(Direction direcao, MapLimits limites);
}
