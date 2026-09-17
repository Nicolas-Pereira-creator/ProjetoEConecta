package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.controlador.ControladorDeCena;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class ControladorMenuLateral {
    private static final Color VERDE = Color.web("#218D2F");

    @FXML private VBox menuLateral;
    @FXML private String estiloSelecionado;
    @FXML private String estiloHover;
    @FXML private String estiloInicio;
    private final Map<Button, String> estilosBase = new LinkedHashMap<>();
    private Button botaoSelecionado;
    private String estiloMenu;
    @FXML private Button botaoInicio;
    @FXML private Button botaoAprovacao;
    @FXML private Button botaoDoar;
    @FXML private Button botaoMinhasDoacoes;
    @FXML private Button botaoMinhasSolicitacoes;
    @FXML private ImageView iconeInicio;
    @FXML private ImageView iconeDoar;
    @FXML private ImageView iconeMinhasDoacoes;
    @FXML private ImageView iconeMinhasSolicitacoes;

    private final Map<Button, ImageView> icones = new LinkedHashMap<>();
    private final Map<Button, Image> imagensNormais = new LinkedHashMap<>();
    private final Map<Button, Image> imagensSelecionadas = new LinkedHashMap<>();

    @FXML
    private void initialize() {
        estiloMenu = menuLateral.getStyle();
        for (Button botao : java.util.List.of(botaoInicio, botaoDoar, botaoMinhasDoacoes,
                botaoMinhasSolicitacoes, botaoAprovacao)) {
            estilosBase.put(botao, botao.getStyle());
            botao.hoverProperty().addListener((o, anterior, atual) -> atualizarEstilo(botao));
        }
        boolean admin = br.com.faitec.econecta.apoio.SessaoUsuario.administrador();
        botaoAprovacao.setVisible(admin);
        botaoAprovacao.setManaged(admin);
        icones.put(botaoInicio, iconeInicio);
        icones.put(botaoDoar, iconeDoar);
        icones.put(botaoMinhasDoacoes, iconeMinhasDoacoes);
        icones.put(botaoMinhasSolicitacoes, iconeMinhasSolicitacoes);
        icones.forEach((botao, icone) -> {
            imagensNormais.put(botao, colorir(icone.getImage(), Color.BLACK));
            imagensSelecionadas.put(botao, colorir(icone.getImage(), VERDE));
        });
        selecionar(null);
    }

    // Mantém a transparência e as bordas suaves do PNG com a cor exata do menu.
    private Image colorir(Image original, Color cor) {
        int largura = (int) original.getWidth();
        int altura = (int) original.getHeight();
        WritableImage imagem = new WritableImage(largura, altura);
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                double alpha = original.getPixelReader().getColor(x, y).getOpacity();
                imagem.getPixelWriter().setColor(x, y,
                        new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), alpha));
            }
        }
        return imagem;
    }

    public void selecionarTela(String tela) {
        switch (tela) {
            case "tela-homepage.fxml", "tela-principal-RecursosDisponiveis.fxml" -> selecionarInicio();
            case "tela-cadastro-recurso.fxml", "tela-cadastro-recursos2.fxml" -> selecionarDoar();
            case "tela-minhas-doacoes.fxml", "tela-principal-Pedidos.fxml" -> selecionarMinhasDoacoes();
            case "tela-minhas-solicitacoes.fxml", "tela-principal-MeusPedidos.fxml",
                 "tela-solicitar-recurso.fxml" -> selecionarMinhasSolicitacoes();
            default -> selecionar(null);
        }
    }

    public void selecionarInicio() { selecionar(botaoInicio); }
    public void selecionarDoar() { selecionar(botaoDoar); }
    public void selecionarMinhasDoacoes() { selecionar(botaoMinhasDoacoes); }
    public void selecionarMinhasSolicitacoes() { selecionar(botaoMinhasSolicitacoes); }

    private void selecionar(Button selecionado) {
        botaoSelecionado = selecionado;
        menuLateral.setStyle(estiloMenu + (selecionado == botaoInicio ? estiloInicio : ""));
        estilosBase.keySet().forEach(this::atualizarEstilo);
        icones.forEach((botao, icone) -> {
            boolean ativo = botao == selecionado;
            botao.setAccessibleHelp(ativo ? "Página atual" : null);
            icone.setImage((ativo ? imagensSelecionadas : imagensNormais).get(botao));
        });
    }

    @FXML private void onInicioClick() { abrir("tela-homepage.fxml"); }
    @FXML private void onAprovacaoClick() {
        try {
            ControladorTelaCadastroRecurso.abrirAprovacao();
        } catch (IOException erro) {
            new Alert(Alert.AlertType.ERROR, "Não foi possível abrir as doações para aprovação.").showAndWait();
        }
    }

    private void atualizarEstilo(Button botao) {
        botao.setStyle(estilosBase.get(botao) + (botao == botaoSelecionado
                ? estiloSelecionado : botao.isHover() ? estiloHover : ""));
    }
    @FXML private void onDoarClick() { abrir("tela-cadastro-recurso.fxml"); }
    @FXML private void onMinhasDoacoesClick() { abrir("tela-minhas-doacoes.fxml"); }
    @FXML private void onMinhasSolicitacoesClick() { abrir("tela-minhas-solicitacoes.fxml"); }

    private void abrir(String tela) {
        try {
            ControladorDeCena.trocarCena(tela);
        } catch (IOException erro) {
            Alert alerta = new Alert(Alert.AlertType.ERROR, "Não foi possível abrir a tela solicitada.");
            alerta.setTitle("E-Conecta");
            alerta.setHeaderText(null);
            alerta.showAndWait();
        }
    }
}
