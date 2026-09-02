package com.example.econecta;

public class TermoResponsabilidade {
    private boolean responsabilidadeDoacao;
    private boolean responsabilidadeEntrega;
    private boolean intermediacaoPlataforma;

    public TermoResponsabilidade(boolean responsabilidadeDoacao, boolean responsabilidadeEntrega,
                                 boolean intermediacaoPlataforma) {
        this.responsabilidadeDoacao = responsabilidadeDoacao;
        this.responsabilidadeEntrega = responsabilidadeEntrega;
        this.intermediacaoPlataforma = intermediacaoPlataforma;
    }

    public boolean aceitarTermo() {
        return responsabilidadeDoacao && responsabilidadeEntrega && intermediacaoPlataforma;
    }
}
