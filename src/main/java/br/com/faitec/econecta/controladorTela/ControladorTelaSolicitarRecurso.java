package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Properties;
import java.util.UUID;

public class ControladorTelaSolicitarRecurso {
    public static final String FXML_PATH = "tela-solicitar-recurso.fxml";
    @FXML private Label textoCategoria;
    @FXML private Label textoQuantidade;
    @FXML private Label textoEndereco;
    @FXML private Label textoDescricao;
    @FXML private Label mensagemFoto;
    @FXML private ImageView imagemRecurso;
    @FXML private TextArea campoMensagem;
    @FXML private TextField campoLocalizacao;
    @FXML private Button botaoSolicitar;
    private Doacao doacao;
    private boolean enviada;

    public void definirDoacao(Doacao doacao) {
        this.doacao = doacao;
        textoCategoria.setText("Categoria: " + doacao.categoria());
        textoQuantidade.setText("Quantidade: " + doacao.quantidade());
        textoEndereco.setText("Endereço: " + doacao.localizacao());
        textoDescricao.setText(doacao.descricao());
        botaoSolicitar.setDisable(false);
        for (String caminho : doacao.fotos()) {
            try {
                Image foto = new Image(Path.of(caminho).toUri().toString(), 308, 180, true, true);
                if (foto.isError()) continue;
                imagemRecurso.setImage(foto);
                mensagemFoto.setVisible(false);
                break;
            } catch (IllegalArgumentException erro) { /* Tenta a próxima foto. */ }
        }
    }

    @FXML private void onSolicitarClick() {
        if (doacao == null || enviada) return;
        if (campoLocalizacao.getText().isBlank() || SessaoUsuario.identificador().isBlank()) {
            avisar(Alert.AlertType.WARNING, "Entre na sua conta e informe sua cidade / UF para solicitar.");
            campoLocalizacao.requestFocus();
            return;
        }
        try {
            if (ControladorArquivoDoacao.lerDoacoes().stream().noneMatch(item ->
                    item.id().equals(doacao.id()) && "Disponível".equalsIgnoreCase(item.status()))) {
                avisar(Alert.AlertType.WARNING, "Esta doação não está mais disponível.");
                return;
            }
            Properties pedido = new Properties();
            pedido.setProperty("doacaoId", doacao.id());
            pedido.setProperty("descricao", doacao.descricao());
            pedido.setProperty("solicitante", SessaoUsuario.identificador());
            pedido.setProperty("mensagem", campoMensagem.getText().trim());
            pedido.setProperty("localizacao", campoLocalizacao.getText().trim());
            pedido.setProperty("status", "Pendente");
            pedido.setProperty("criadaEm", Instant.now().toString());
            Path pasta = Path.of("dados", "solicitacoes");
            Files.createDirectories(pasta);
            Path arquivo = pasta.resolve(UUID.randomUUID() + ".properties");
            try (var saida = Files.newOutputStream(arquivo, java.nio.file.StandardOpenOption.CREATE_NEW)) {
                pedido.store(saida, "Solicitacao de recurso");
            } catch (IOException erro) {
                try { Files.deleteIfExists(arquivo); } catch (IOException limpeza) { erro.addSuppressed(limpeza); }
                throw erro;
            }
            enviada = true;
            botaoSolicitar.setDisable(true);
            campoMensagem.setEditable(false);
            campoLocalizacao.setEditable(false);
            avisar(Alert.AlertType.INFORMATION, "Solicitação registrada localmente como pendente.");
        } catch (IOException erro) {
            avisar(Alert.AlertType.ERROR, "Não foi possível salvar a solicitação. Tente novamente.");
        }
    }

    @FXML private void onVoltarClick() throws IOException {
        ControladorDeCena.trocarCena(ControladorTelaHomePage.FXML_PATH);
    }

    private void avisar(Alert.AlertType tipo, String texto) {
        Alert alerta = new Alert(tipo, texto);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
