package br.com.faitec.econecta.apoio;

import br.com.faitec.econecta.cadastros.Doacao;
import java.text.Normalizer;
import java.util.*;

public record ResumoAdministrativo(int total, long disponiveis, long aguardandoAnalise,
                                  long finalizadas, Map<String, Long> categorias, List<Doacao> recentes) {
    public static ResumoAdministrativo calcular(List<Doacao> doacoes) {
        Map<String, Long> categorias = new LinkedHashMap<>();
        for (String categoria : List.of("Alimentos", "Roupas", "Eletrônicos", "Outros")) categorias.put(categoria, 0L);
        for (Doacao doacao : doacoes) categorias.merge(categoria(doacao.categoria()), 1L, Long::sum);
        List<Doacao> recentes = new ArrayList<>(doacoes);
        Collections.reverse(recentes);
        return new ResumoAdministrativo(doacoes.size(), contar(doacoes, "Disponível"),
                contar(doacoes, "Em análise"), contar(doacoes, "Finalizada"),
                Collections.unmodifiableMap(categorias), List.copyOf(recentes.subList(0, Math.min(5, recentes.size()))));
    }

    private static long contar(List<Doacao> doacoes, String status) {
        return doacoes.stream().filter(d -> status(d.status()).equals(status)).count();
    }

    public static String normalizar(String valor) {
        return Normalizer.normalize(valor == null ? "" : valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replace('_', ' ').trim().replaceAll("\\s+", " ");
    }

    public static String status(String valor) {
        return switch (normalizar(valor)) {
            case "disponivel" -> "Disponível";
            case "", "em analise", "aguardando analise", "pendente" -> "Em análise";
            case "concluido", "concluida", "doado", "doada", "finalizado", "finalizada" -> "Finalizada";
            case "reservado", "reservada" -> "Reservada";
            case "solicitado", "solicitada" -> "Solicitada";
            case "recusado", "recusada" -> "Recusada";
            default -> valor;
        };
    }

    private static String categoria(String valor) {
        return switch (normalizar(valor)) {
            case "alimento", "alimentos" -> "Alimentos";
            case "roupa", "roupas", "vestuario" -> "Roupas";
            case "eletronico", "eletronicos" -> "Eletrônicos";
            default -> "Outros";
        };
    }
}
