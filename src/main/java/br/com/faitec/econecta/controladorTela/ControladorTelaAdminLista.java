package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.ResumoAdministrativo;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoDoacao;
import br.com.faitec.econecta.manipulacaoArquivo.ControladorArquivoUsuario;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import java.io.IOException;
import java.util.List;

public class ControladorTelaAdminLista {
    @FXML private BorderPane raiz;
    @FXML private TableView<List<String>> tabela;
    @FXML private Label mensagem;

    @FXML private void initialize() {
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Nenhum cadastro encontrado."));
        boolean usuarios = "usuarios".equals(raiz.getUserData());
        List<String> titulos = usuarios ? List.of("Nome", "Tipo de pessoa", "Perfil")
                : List.of("Descrição", "Categoria", "Quantidade", "Status", "Cidade / UF");
        for (int i = 0; i < titulos.size(); i++) {
            int indice = i;
            TableColumn<List<String>, String> coluna = new TableColumn<>(titulos.get(i));
            coluna.setCellValueFactory(dados -> new ReadOnlyStringWrapper(dados.getValue().get(indice)));
            tabela.getColumns().add(coluna);
        }
        atualizar();
    }

    @FXML private void atualizar() {
        try {
            if ("usuarios".equals(raiz.getUserData())) {
                tabela.getItems().setAll(ControladorArquivoUsuario.lerUsuarios().stream()
                        .map(u -> List.of(u.getNome(), u.getTipo(), u.getTipoCadastro())).toList());
            } else {
                tabela.getItems().setAll(ControladorArquivoDoacao.lerDoacoes().stream()
                        .map(d -> List.of(d.descricao(), d.categoria(), String.valueOf(d.quantidade()),
                                ResumoAdministrativo.status(d.status()), d.localizacao())).toList());
            }
            mensagem.setText(tabela.getItems().size() + " cadastro(s)");
        } catch (IOException erro) {
            tabela.getItems().clear();
            mensagem.setText("Não foi possível carregar os cadastros. " + erro.getMessage());
        }
    }
}
