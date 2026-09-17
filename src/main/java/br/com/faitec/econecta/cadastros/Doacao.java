package br.com.faitec.econecta.cadastros;

import java.util.List;

public record Doacao(String id, String descricao, String categoria, String status,
                     int quantidade, String estadoItem, String estadoEndereco,
                     String cidade, String endereco, String contato, List<String> fotos, String doador) {
    public String localizacao() {
        return cidade + " / " + estadoEndereco;
    }
}
