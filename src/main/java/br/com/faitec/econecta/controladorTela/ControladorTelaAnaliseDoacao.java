package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.*;
import java.io.IOException;
import java.nio.file.Path;

public class ControladorTelaAnaliseDoacao {
    @FXML private Label doador, categoria, quantidade, descricao, endereco, contato, estado, mensagemFoto, contador;
    @FXML private ImageView foto;
    @FXML private Label situacao;
    @FXML private Button aprovar, reprovar, solicitar, anterior, proxima;
    private Doacao doacao;
    private int indice;

    public void definirDoacao(Doacao selecionada) {
        if (!SessaoUsuario.administrador()) throw new IllegalArgumentException("Acesso exclusivo do administrador.");
        try {
            doacao = ControladorArquivoDoacao.lerDoacoes().stream().filter(d -> d.id().equals(selecionada.id()))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("Doação não encontrada."));
            doador.setText(ControladorArquivoUsuario.lerUsuarios().stream()
                    .filter(u -> u.getCpfCnpj().equals(doacao.doador())).map(u -> u.getNome())
                    .findFirst().orElse("Não identificado"));
            categoria.setText(doacao.categoria());
            quantidade.setText(Integer.toString(doacao.quantidade()));
            descricao.setText(doacao.descricao());
            endereco.setText((doacao.endereco().isBlank() ? "" : doacao.endereco() + " — ") + doacao.localizacao());
            contato.setText(doacao.contato().isBlank() ? "Não informado" : doacao.contato());
            estado.setText(switch (doacao.estadoItem()) {
                case "NOVO" -> "Novo"; case "OTIMO" -> "Usado - ótimo estado";
                case "BOM" -> "Usado - bom estado"; case "SINAIS_DE_USO" -> "Usado - com sinais de uso";
                default -> doacao.estadoItem();
            });
            boolean pendente = "Em análise".equals(doacao.status());
            boolean disponivel = "Disponível".equals(br.com.faitec.econecta.apoio.ResumoAdministrativo.status(doacao.status()));
            situacao.setText(pendente ? "Em análise — confira o recurso antes de aprovar ou reprovar."
                    : "Status: " + doacao.status() + ". Somente doações em análise podem ser aprovadas ou reprovadas.");
            aprovar.setDisable(!pendente); reprovar.setDisable(!pendente);
            solicitar.setDisable(!disponivel);
            indice = 0;
            exibirFoto();
        } catch (IOException e) { throw new IllegalArgumentException("Não foi possível carregar a doação.", e); }
    }

    private void exibirFoto() {
        foto.setImage(null);
        mensagemFoto.setText("Sem foto disponível"); mensagemFoto.setVisible(true);
        int total = doacao.fotos().size();
        anterior.setDisable(total < 2); proxima.setDisable(total < 2);
        contador.setText(total == 0 ? "" : (indice + 1) + " / " + total);
        if (total == 0) return;
        try {
            Image imagem = new Image(Path.of(doacao.fotos().get(indice)).toUri().toString(), 240, 290, true, true);
            foto.setImage(imagem); mensagemFoto.setVisible(imagem.isError());
        } catch (IllegalArgumentException e) { mensagemFoto.setText("Foto indisponível"); }
    }
    @FXML private void anterior() { mudarFoto(-1); }
    @FXML private void proxima() { mudarFoto(1); }
    private void mudarFoto(int delta) {
        if (doacao == null || doacao.fotos().isEmpty()) return;
        indice = Math.floorMod(indice + delta, doacao.fotos().size()); exibirFoto();
    }
    @FXML private void aprovar() { avaliar(true); }
    @FXML private void reprovar() { avaliar(false); }
    @FXML private void solicitar() {
        if (doacao == null) return;
        try {
            ControladorDeCena.<ControladorTelaSolicitarRecurso>trocarCena(
                    ControladorTelaSolicitarRecurso.FXML_PATH,
                    controller -> controller.definirDoacao(doacao));
        } catch (IOException | IllegalArgumentException erro) {
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir a solicitação.").showAndWait();
        }
    }
    private void avaliar(boolean aceita) {
        if (doacao == null) return;
        try {
            ControladorArquivoDoacao.avaliarRecurso(doacao.id(), aceita);
        } catch (IOException | IllegalArgumentException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait(); return;
        }
        aprovar.setDisable(true); reprovar.setDisable(true);
        cancelar();
    }
    @FXML private void cancelar() {
        try { ControladorDeCena.trocarCena("tela-admin-doacoes.fxml"); }
        catch (IOException e) { new Alert(Alert.AlertType.ERROR, "Não foi possível voltar à tabela de doações.").showAndWait(); }
    }
}
