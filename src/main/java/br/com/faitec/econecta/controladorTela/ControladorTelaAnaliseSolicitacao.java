package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoSolicitacao;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.Properties;

public class ControladorTelaAnaliseSolicitacao {
    public static final String FXML_PATH = "tela-analise-solicitacao.fxml";

    @FXML private Label textoCategoria, textoQuantidade, textoDescricao, textoEstado, textoEndereco, textoSolicitante;
    @FXML private Label mensagemFoto, contadorFotos;
    @FXML private ImageView imagemRecurso;
    @FXML private HBox navegacaoFotos;
    @FXML private Button botaoAprovar, botaoRecusar;

    private Doacao doacao;
    private Properties pedido;
    private int indiceFoto;

    public void definirDoacao(Doacao selecionada) {
        try {
            doacao = ControladorArquivoDoacao.lerDoacoes().stream()
                    .filter(d -> d.id().equals(selecionada.id()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Doação não encontrada."));
            pedido = ControladorArquivoSolicitacao.buscarPorDoacao(doacao.id())
                    .orElseThrow(() -> new IllegalArgumentException("Nenhuma solicitação ativa para esta doação."));
            if (!SessaoUsuario.administrador() && !SessaoUsuario.identificador().equals(doacao.doador())) {
                throw new IllegalArgumentException("Somente o doador ou administrador pode avaliar esta solicitação.");
            }
            preencher();
        } catch (IOException erro) {
            throw new IllegalArgumentException("Não foi possível carregar a solicitação.", erro);
        }
    }

    private void preencher() {
        textoCategoria.setText(doacao.categoria());
        textoQuantidade.setText(Integer.toString(doacao.quantidade()));
        textoDescricao.setText(doacao.descricao());
        textoEstado.setText(estadoItemLegivel(doacao.estadoItem()));
        textoEndereco.setText((doacao.endereco().isBlank() ? "" : doacao.endereco() + " - ") + doacao.localizacao());
        textoSolicitante.setText(pedido.getProperty("solicitanteNome", pedido.getProperty("solicitante", "")));
        boolean podeAvaliar = "Solicitada".equals(pedido.getProperty("status", ""));
        botaoAprovar.setDisable(!podeAvaliar);
        botaoRecusar.setDisable(!podeAvaliar);
        indiceFoto = 0;
        atualizarFoto();
    }

    @FXML private void aprovar() {
        try {
            ControladorArquivoSolicitacao.aprovar(pedido);
            botaoAprovar.setDisable(true);
            botaoRecusar.setDisable(true);
            mostrarAceita();
        } catch (IOException | IllegalArgumentException erro) {
            new Alert(Alert.AlertType.ERROR, erro.getMessage()).showAndWait();
        }
    }

    @FXML private void recusar() {
        try {
            ControladorArquivoSolicitacao.recusar(pedido);
            botaoAprovar.setDisable(true);
            botaoRecusar.setDisable(true);
            ModalEConecta.solicitacaoRecusada();
            voltar();
        } catch (IOException | IllegalArgumentException erro) {
            new Alert(Alert.AlertType.ERROR, erro.getMessage()).showAndWait();
        }
    }

    private void mostrarAceita() {
        if (ModalEConecta.solicitacaoAceita()) {
            abrirWhatsApp(pedido.getProperty("solicitanteTelefone", ""));
        }
        try { voltar(); } catch (IOException erro) {
            new Alert(Alert.AlertType.ERROR, "Não foi possível voltar para suas doações.").showAndWait();
        }
    }

    private void abrirWhatsApp(String telefone) {
        String numero = telefone == null ? "" : telefone.replaceAll("\\D", "");
        if (numero.isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Telefone do solicitante não encontrado.").showAndWait();
            return;
        }
        try {
            Thread navegador = new Thread(() -> {
                try {
                    if (!Desktop.isDesktopSupported()) throw new UnsupportedOperationException();
                    Desktop.getDesktop().browse(URI.create("https://wa.me/55" + numero));
                } catch (IOException | UnsupportedOperationException erro) {
                    Platform.runLater(() -> new Alert(Alert.AlertType.ERROR,
                            "Não foi possível abrir o WhatsApp.").showAndWait());
                }
            }, "abrir-whatsapp");
            navegador.setDaemon(true);
            navegador.start();
        } catch (RuntimeException erro) {
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir o WhatsApp.").showAndWait();
        }
    }

    @FXML private void voltar() throws IOException {
        ControladorDeCena.trocarCena(SessaoUsuario.administrador()
                ? "tela-admin-home.fxml" : "tela-minhas-doacoes.fxml");
    }

    @FXML private void fotoAnterior() { mudarFoto(-1); }
    @FXML private void proximaFoto() { mudarFoto(1); }

    private void mudarFoto(int delta) {
        if (doacao == null || doacao.fotos().isEmpty()) return;
        indiceFoto = Math.floorMod(indiceFoto + delta, doacao.fotos().size());
        atualizarFoto();
    }

    private void atualizarFoto() {
        imagemRecurso.setImage(null);
        mensagemFoto.setVisible(true);
        if (doacao == null || doacao.fotos().isEmpty()) {
            contadorFotos.setText("");
            navegacaoFotos.setVisible(false);
            navegacaoFotos.setManaged(false);
            return;
        }
        navegacaoFotos.setVisible(doacao.fotos().size() > 1);
        navegacaoFotos.setManaged(doacao.fotos().size() > 1);
        contadorFotos.setText((indiceFoto + 1) + " / " + doacao.fotos().size());
        try {
            Image imagem = new Image(Path.of(doacao.fotos().get(indiceFoto)).toUri().toString(), 236, 292, true, true);
            imagemRecurso.setImage(imagem);
            mensagemFoto.setVisible(imagem.isError());
        } catch (IllegalArgumentException erro) {
            mensagemFoto.setText("Foto indisponível");
        }
    }

    private static String estadoItemLegivel(String estado) {
        return switch (estado) {
            case "NOVO" -> "Novo";
            case "OTIMO" -> "Usado - ótimo estado";
            case "BOM" -> "Usado - bom estado";
            case "SINAIS_DE_USO" -> "Usado - com sinais de uso";
            default -> estado == null ? "" : estado;
        };
    }
}
