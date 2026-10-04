package solidexercicio10.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import solidexercicio10.model.Dificuldade;
import solidexercicio10.model.Ranking;

/**
 * Persistência do ranking em arquivo JSON.
 *
 * <p>Reaproveita a lógica de {@code loadRanking}, {@code saveRanking} e
 * {@code parseRankingJson} do Main original, com o mesmo formato de
 * arquivo. A ordenação passou para {@code RankingService}.</p>
 *
 * <p>Falhas de escrita e de exclusão viram {@link UncheckedIOException};
 * a camada de apresentação decide como avisar o usuário.</p>
 */
public class JsonRankingRepository implements RankingRepository {
    private final Path caminho;

    public JsonRankingRepository(String arquivo) {
        this.caminho = Paths.get(arquivo);
    }

    @Override
    public List<Ranking> carregar() {
        if (!Files.exists(caminho)) {
            return new ArrayList<>();
        }
        try {
            String json = new String(Files.readAllBytes(caminho), StandardCharsets.UTF_8).trim();
            return deJson(json);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    @Override
    public void salvar(List<Ranking> ranking) {
        try {
            Files.write(caminho, paraJson(ranking).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void limpar() {
        try {
            Files.deleteIfExists(caminho);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String paraJson(List<Ranking> ranking) {
        StringBuilder builder = new StringBuilder();
        builder.append("[");
        for (int i = 0; i < ranking.size(); i++) {
            Ranking entry = ranking.get(i);
            builder.append("{\"name\":\"")
                    .append(entry.getNome().replace("\"", "\\\""))
                    .append("\",\"score\":")
                    .append(entry.getPontuacao())
                    .append(",\"dificuldade\":\"")
                    .append(entry.getDificuldade().name())
                    .append("\",\"passageirosColetados\":")
                    .append(entry.getPassageirosColetados())
                    .append(",\"dataHora\":\"")
                    .append(entry.getDataHora())
                    .append("\",\"tempoJogo\":")
                    .append(entry.getTempoJogo())
                    .append("}");
            if (i < ranking.size() - 1) {
                builder.append(",");
            }
        }
        builder.append("]");
        return builder.toString();
    }

    private List<Ranking> deJson(String json) {
        List<Ranking> ranking = new ArrayList<>();
        if (json.isEmpty() || json.equals("[]")) {
            return ranking;
        }
        json = json.trim();
        if (json.startsWith("[")) {
            json = json.substring(1);
        }
        if (json.endsWith("]")) {
            json = json.substring(0, json.length() - 1);
        }

        int index = 0;
        while (index < json.length()) {
            int start = json.indexOf('{', index);
            if (start < 0) break;
            int end = json.indexOf('}', start);
            if (end < 0) break;
            String object = json.substring(start + 1, end);
            String name = null;
            Integer score = null;
            Dificuldade dificuldade = Dificuldade.MEDIO;
            int passageirosColetados = 0;
            String dataHora = "";
            long tempoJogo = 0;

            for (String part : object.split(",")) {
                String[] pair = part.split(":", 2);
                if (pair.length != 2) continue;
                String key = pair[0].trim().replaceAll("\"", "");
                String value = pair[1].trim();

                if (key.equals("name")) {
                    if (value.startsWith("\"") && value.endsWith("\"")) {
                        name = value.substring(1, value.length() - 1).replace("\\\"", "\"");
                    }
                } else if (key.equals("score")) {
                    try {
                        score = Integer.parseInt(value);
                    } catch (NumberFormatException ignored) {
                    }
                } else if (key.equals("dificuldade")) {
                    if (value.startsWith("\"") && value.endsWith("\"")) {
                        dificuldade = Dificuldade.deString(value.substring(1, value.length() - 1));
                    }
                } else if (key.equals("passageirosColetados")) {
                    try {
                        passageirosColetados = Integer.parseInt(value);
                    } catch (NumberFormatException ignored) {
                    }
                } else if (key.equals("dataHora")) {
                    if (value.startsWith("\"") && value.endsWith("\"")) {
                        dataHora = value.substring(1, value.length() - 1);
                    }
                } else if (key.equals("tempoJogo")) {
                    try {
                        tempoJogo = Long.parseLong(value);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            if (name != null && score != null) {
                ranking.add(new Ranking(name, score, dificuldade, passageirosColetados, dataHora, tempoJogo));
            }
            index = end + 1;
        }
        return ranking;
    }
}
