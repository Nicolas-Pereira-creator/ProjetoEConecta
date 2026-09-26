package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoSolicitacao;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.IOException;
import java.nio.file.Path;

public class ControladorTelaSolicitarRecurso {
    public static final String FXML_PATH = "tela-solicitar-recurso.fxml";
    @FXML private Label textoCategoria;
    @FXML private Label textoQuantidade;
    @FXML private Label textoEndereco;
    @FXML private Label textoDescricao;
    @FXML private Label mensagemFoto;
    @FXML private ImageView imagemRecurso;
    @FXML private Label textoDoador;
    @FXML private Label textoContato;
    @FXML private Label mensagem;

    @FXML private Button botaoSolicitar;
    private Doacao doacao;
    private boolean enviada;

    public void definirDoacao(Doacao doacao) {
        this.doacao = doacao;
        enviada = false;
        mensagem.setText("");
        imagemRecurso.setImage(null);
        mensagemFoto.setVisible(true);
        botaoSolicitar.setText("Solicitar");
        textoCategoria.setText("Categoria: " + doacao.categoria());
        textoQuantidade.setText("Quantidade: " + doacao.quantidade());
        textoEndereco.setText("CEP: " + (doacao.cep().isBlank() ? "Não informado" : doacao.cep())
                + "\nCidade: " + (doacao.cidade() == null || doacao.cidade().isBlank() ? "Não informada" : doacao.cidade()));
        textoContato.setText("Contato liberado após aprovação do doador.");
        textoDoador.setText("Doador: Não informado");
        try {
            br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario.lerUsuarios().stream()
                .filter(u -> u.getCpfCnpj().equals(doacao.doador())).findFirst()
                .ifPresent(u -> textoDoador.setText("Doador: " + u.getNome()));
        } catch (IOException erro) { textoDoador.setText("Doador: indisponível"); }
        textoDescricao.setText(doacao.descricao());
        botaoSolicitar.setDisable(SessaoUsuario.identificador().equals(doacao.doador()));
        if (botaoSolicitar.isDisabled()) mensagem.setText("Esta doação foi cadastrada por você.");
        for (String caminho : doacao.fotos()) {
            try {
                Image foto = new Image(Path.of(caminho).toUri().toString(), 236, 292, true, true);
                if (foto.isError()) continue;
                imagemRecurso.setImage(foto);
                mensagemFoto.setVisible(false);
                break;
            } catch (IllegalArgumentException erro) { }
        }
    }

    @FXML private void onSolicitarClick() {
        if (doacao == null || enviada) return;
        if (SessaoUsuario.identificador().isBlank()) {
            avisar(Alert.AlertType.WARNING, "Entre na sua conta para solicitar.");
            return;
        }
        if (SessaoUsuario.identificador().equals(doacao.doador())) return;
        try {
            if (ControladorArquivoDoacao.lerDoacoes().stream().noneMatch(item ->
                    item.id().equals(doacao.id()) && br.com.faitec.econecta.apoio.ResumoAdministrativo.status(item.status()).equals("Disponível"))) {
                avisar(Alert.AlertType.WARNING, "Esta doação não está mais disponível.");
                return;
            }
            ControladorArquivoSolicitacao.criar(doacao);
            enviada = true;
            botaoSolicitar.setDisable(true);
            botaoSolicitar.setText("Solicitada");
            ModalEConecta.solicitacaoEnviada();
            ControladorDeCena.trocarCena("tela-minhas-solicitacoes.fxml");
        } catch (IOException | IllegalArgumentException erro) {
            avisar(Alert.AlertType.ERROR, erro.getMessage().isBlank()
                    ? "Não foi possível salvar a solicitação. Tente novamente." : erro.getMessage());
        }
    }

    @FXML private void onVoltarClick() throws IOException {
        ControladorDeCena.trocarCena(ControladorTelaHomePage.FXML_PATH);
    }

    private void avisar(Alert.AlertType tipo, String texto) {
        mensagem.setText(texto);
    }
}
