package solidexercicio10.model;

/**
 * Contrato mínimo de qualquer elemento que ocupa uma posição no mapa.
 *
 * <p><b>ISP:</b> só expõe as coordenadas. Quem precisa apenas saber
 * "onde está" (colisão, renderização) não depende de mais nada.</p>
 */
public interface Coordinates {
    int getX();

    int getY();
}
