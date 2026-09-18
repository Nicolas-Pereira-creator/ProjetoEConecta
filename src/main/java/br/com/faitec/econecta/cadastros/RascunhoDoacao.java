package br.com.faitec.econecta.cadastros;

import java.util.UUID;

public class RascunhoDoacao {
    public static RascunhoDoacao atual = new RascunhoDoacao();
    public final String id = UUID.randomUUID().toString();
    public String categoria = "";
    public String descricao = "";
    public String status = "Em análise";
    public String quantidade = "";
    public String estadoItem = "OTIMO";
    public String estadoEndereco = "";
    public String cidade = "";
    public String endereco = "";
    public String contato = "";
    public String cep = "";
    public String rua = "";
    public String numero = "";
    public String complemento = "";

    public void validar() {
        if (categoria.isBlank() || descricao.isBlank() || status.isBlank()
                || cep.isBlank() || estadoItem.isBlank()) {
            throw new IllegalArgumentException("Preencha os campos obrigatórios marcados com *.");
        }
        if (!cep.matches("\\d{8}")) {
            throw new IllegalArgumentException("Informe o CEP com 8 números.");
        }
        try {
            if (Integer.parseInt(quantidade) <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe uma quantidade inteira maior que zero.");
        }
    }

    public String montarEndereco() {
        StringBuilder completo = new StringBuilder();
        if (!cep.isBlank()) completo.append("CEP ").append(cep);
        if (!rua.isBlank()) {
            if (!completo.isEmpty()) completo.append(" - ");
            completo.append(rua);
        }
        if (!numero.isBlank()) completo.append(", nº ").append(numero);
        if (!complemento.isBlank()) completo.append(" - ").append(complemento);
        return completo.toString();
    }
}
