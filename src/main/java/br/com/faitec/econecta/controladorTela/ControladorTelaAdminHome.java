package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.ResumoAdministrativo;
import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class ControladorTelaAdminHome {
    @FXML private String estiloLegenda, estiloFoto, estiloSelo, estiloDisponivel,
            estiloReservada, estiloAnalise, estiloFinalizada;
    @FXML private Label totalDoacoes, doacoesDisponiveis, doacoesAnalise, doacoesFinalizadas, totalUsuarios;
    @FXML private Label mensagem, semCategorias, semRecentes;
    @FXML private PieChart graficoCategorias;
    @FXML private VBox legendaCategorias, listaRecentes;
    @FXML private String corAlimentos, corRoupas, corEletronicos, corOutros, estiloMarcador, estiloFatia;

    @FXML private void initialize() { atualizar(); }

    @FXML private void atualizar() {
        mensagem.setText("");
        try {
            var resumo = ResumoAdministrativo.calcular(ControladorArquivoDoacao.lerDoacoes());
            totalDoacoes.setText(String.valueOf(resumo.total()));
            doacoesDisponiveis.setText(String.valueOf(resumo.disponiveis()));
            doacoesAnalise.setText(String.valueOf(resumo.aguardandoAnalise()));
            doacoesFinalizadas.setText(String.valueOf(resumo.finalizadas()));
            preencherGrafico(resumo);
            listaRecentes.getChildren().clear();
            resumo.recentes().forEach(d -> listaRecentes.getChildren().add(criarRecente(d)));
            semRecentes.setVisible(resumo.total() == 0);
            semRecentes.setManaged(resumo.total() == 0);
        } catch (IOException erro) {
            for (Label total : List.of(totalDoacoes, doacoesDisponiveis, doacoesAnalise, doacoesFinalizadas)) total.setText("—");
            graficoCategorias.getData().clear();
            legendaCategorias.getChildren().clear();
            listaRecentes.getChildren().clear();
            semCategorias.setText("Dados indisponíveis");
            semCategorias.setVisible(true);
            semRecentes.setVisible(false);
            semRecentes.setManaged(false);
            mensagem.setText("Não foi possível carregar as doações. " + erro.getMessage());
        }
        try {
            totalUsuarios.setText(String.valueOf(ControladorArquivoUsuario.lerUsuarios().size()));
        } catch (IOException erro) {
            totalUsuarios.setText("—");
            mensagem.setText(mensagem.getText() + " Não foi possível carregar os usuários. " + erro.getMessage());
        }
        mensagem.setVisible(!mensagem.getText().isBlank());
        mensagem.setManaged(mensagem.isVisible());
    }

    private void preencherGrafico(ResumoAdministrativo resumo) {
        graficoCategorias.getData().clear();
        legendaCategorias.getChildren().clear();
        semCategorias.setText("Nenhuma doação cadastrada");
        semCategorias.setVisible(resumo.total() == 0);
        int indice = 0;
        for (var categoria : resumo.categorias().entrySet()) {
            String cor = List.of(corAlimentos, corRoupas, corEletronicos, corOutros).get(indice++);
            String texto = categoria.getKey() + " · " + categoria.getValue();
            Label marcador = new Label();
            marcador.setMinSize(16, 16);
            marcador.setMaxSize(16, 16);
            marcador.setStyle(estiloMarcador.formatted(cor));
            Label nome = new Label(texto);
            nome.setStyle(estiloLegenda);
            HBox linha = new HBox(9, marcador, nome);
            linha.setAlignment(Pos.CENTER_LEFT);
            legendaCategorias.getChildren().add(linha);
            if (categoria.getValue() == 0) continue;
            PieChart.Data fatia = new PieChart.Data(categoria.getKey(), categoria.getValue());
            fatia.nodeProperty().addListener((obs, antes, node) -> {
                if (node != null) {
                    node.setStyle(estiloFatia.formatted(cor));
                    String detalhe = texto + String.format(java.util.Locale.forLanguageTag("pt-BR"),
                            " (%.1f%%)", 100.0 * categoria.getValue() / resumo.total());
                    Tooltip.install(node, new Tooltip(detalhe));
                    node.setAccessibleText(detalhe);
                }
            });
            graficoCategorias.getData().add(fatia);
        }
    }

    private HBox criarRecente(Doacao doacao) {
        StackPane foto = new StackPane(new Label("Sem foto"));
        foto.setMinSize(66, 66);
        foto.setMaxSize(66, 66);
        foto.setStyle(estiloFoto);
        for (String caminho : doacao.fotos()) {
            try {
                Image imagem = new Image(Path.of(caminho).toUri().toString(), 66, 66, true, true);
                if (imagem.isError()) continue;
                ImageView view = new ImageView(imagem);
                view.setAccessibleText(doacao.descricao());
                foto.getChildren().setAll(view);
                break;
            } catch (IllegalArgumentException erro) { /* Mantém a imagem alternativa. */ }
        }
        Label descricao = new Label(doacao.descricao());
        descricao.setWrapText(true);
        descricao.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(descricao, Priority.ALWAYS);
        String status = ResumoAdministrativo.status(doacao.status());
        Label selo = new Label(status);
        selo.setMinWidth(Region.USE_PREF_SIZE);
        selo.setStyle(estiloSelo + switch (status) {
            case "Disponível" -> estiloDisponivel;
            case "Reservada" -> estiloReservada;
            case "Em análise" -> estiloAnalise;
            default -> estiloFinalizada;
        });
        HBox linha = new HBox(12, foto, descricao, selo);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }
}
