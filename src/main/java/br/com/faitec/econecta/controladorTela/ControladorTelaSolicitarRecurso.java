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
        textoEndereco.setText("Endereço: " + (doacao.endereco().isBlank() ? "" : doacao.endereco() + " - ") + doacao.localizacao());
        textoContato.setText("Contato: " + (doacao.contato().isBlank() ? "Não informado" : doacao.contato()));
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
            } catch (IllegalArgumentException erro) { /* Tenta a próxima foto. */ }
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
            Path pasta = Path.of("dados", "solicitacoes");
            Files.createDirectories(pasta);
            try (var arquivos = Files.list(pasta)) {
                for (Path arquivo : arquivos.filter(p -> p.toString().endsWith(".properties")).toList()) {
                    Properties anterior = new Properties();
                    try (var entrada = Files.newInputStream(arquivo)) { anterior.load(entrada); }
                    if (doacao.id().equals(anterior.getProperty("doacaoId"))
                            && SessaoUsuario.identificador().equals(anterior.getProperty("solicitante"))) {
                        avisar(Alert.AlertType.WARNING, "Você já solicitou esta doação. Veja Minhas Solicitações.");
                        return;
                    }
                }
            }
            String cidade = br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario.lerUsuarios().stream()
                    .filter(u -> u.getCpfCnpj().equals(SessaoUsuario.identificador()))
                    .map(u -> u.getCidade()).findFirst().orElse("");
            Properties pedido = new Properties();
            pedido.setProperty("doacaoId", doacao.id());
            pedido.setProperty("descricao", doacao.descricao());
            pedido.setProperty("solicitante", SessaoUsuario.identificador());
            pedido.setProperty("doador", doacao.doador());
            pedido.setProperty("mensagem", "");
            pedido.setProperty("localizacao", cidade);
            pedido.setProperty("status", "Pendente");
            pedido.setProperty("criadaEm", Instant.now().toString());
            Path arquivo = pasta.resolve(UUID.randomUUID() + ".properties");
            try (var saida = Files.newOutputStream(arquivo, java.nio.file.StandardOpenOption.CREATE_NEW)) {
                pedido.store(saida, "Solicitacao de recurso");
            } catch (IOException erro) {
                try { Files.deleteIfExists(arquivo); } catch (IOException limpeza) { erro.addSuppressed(limpeza); }
                throw erro;
            }
            enviada = true;
            botaoSolicitar.setDisable(true);
            botaoSolicitar.setText("Solicitada");
            avisar(Alert.AlertType.INFORMATION, "Solicitação enviada! Acompanhe o pedido pendente em Minhas Solicitações.");
        } catch (IOException | IllegalArgumentException erro) {
            avisar(Alert.AlertType.ERROR, "Não foi possível salvar a solicitação. Tente novamente.");
        }
    }

    @FXML private void onVoltarClick() throws IOException {
        ControladorDeCena.trocarCena(ControladorTelaHomePage.FXML_PATH);
    }

    private void avisar(Alert.AlertType tipo, String texto) {
        mensagem.setText(texto);
    }
}
