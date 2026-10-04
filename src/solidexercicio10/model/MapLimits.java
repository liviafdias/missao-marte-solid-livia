package solidexercicio10.model;

/**
 * Limites do mapa quadrado de {@code -tamanho} a {@code +tamanho}.
 *
 * <p>Substitui os quatro parâmetros {@code minX, maxX, minY, maxY}
 * que no original eram repetidos em várias assinaturas.</p>
 */
public class MapLimits {
    private final int minX;
    private final int maxX;
    private final int minY;
    private final int maxY;

    public MapLimits(int tamanho) {
        this.minX = -tamanho;
        this.maxX = tamanho;
        this.minY = -tamanho;
        this.maxY = tamanho;
    }

    public boolean contem(int x, int y) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY;
    }

    public int getMinX() {
        return minX;
    }

    public int getMaxX() {
        return maxX;
    }

    public int getMinY() {
        return minY;
    }

    public int getMaxY() {
        return maxY;
    }
}
