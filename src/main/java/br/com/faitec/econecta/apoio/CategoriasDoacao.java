package br.com.faitec.econecta.apoio;

import java.util.List;

public final class CategoriasDoacao {
    private CategoriasDoacao() {}

    public static final List<String> OPCOES = List.of(
            "Alimentos", "Roupas e calçados", "Móveis", "Eletrodomésticos",
            "Eletrônicos", "Livros e materiais escolares", "Brinquedos",
            "Higiene e limpeza", "Outros");
}
