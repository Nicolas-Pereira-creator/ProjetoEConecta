package br.com.faitec.econecta.cadastros;

import java.util.UUID;

// Mantém os dados entre as etapas Informações e Revisar.
public class RascunhoDoacao {
    public static RascunhoDoacao atual = new RascunhoDoacao();
    public final String id = UUID.randomUUID().toString();
    public String categoria = "";
    public String descricao = "";
    public String status = "Disponível";
    public String quantidade = "";
    public String estadoItem = "OTIMO";
    public String estadoEndereco = "";
    public String cidade = "";
    public String endereco = "";
    public String contato = "";

    public void validar() {
        if (categoria.isBlank() || descricao.isBlank() || status.isBlank()
                || estadoEndereco.isBlank() || cidade.isBlank() || estadoItem.isBlank()) {
            throw new IllegalArgumentException("Preencha os campos obrigatórios marcados com *.");
        }
        try {
            if (Integer.parseInt(quantidade) <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe uma quantidade inteira maior que zero.");
        }
    }
}
