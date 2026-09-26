package br.com.faitec.econecta.cadastros;

import java.util.List;

public record Doacao(String id, String descricao, String categoria, String status,
                     int quantidade, String estadoItem, String estadoEndereco,
                     String cidade, String endereco, String contato, List<String> fotos, String doador) {
    public String localizacao() {
        return cidade + " / " + estadoEndereco;
    }

    public String cep() {
        var resultado = java.util.regex.Pattern.compile("(?i)\\bCEP\\s*:?\\s*([0-9]{5})-?([0-9]{3})(?![0-9])")
                .matcher(endereco == null ? "" : endereco);
        return resultado.find() ? resultado.group(1) + "-" + resultado.group(2) : "";
    }
}
