package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.apoio.ResumoAdministrativo;
import br.com.faitec.econecta.cadastros.*;
import br.com.faitec.econecta.controlador.ControladorDeCena;
import br.com.faitec.econecta.manipulacaoArquivo.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;

public class ControladorTelaAdminLista {
    @FXML private BorderPane raiz;
    @FXML private TableView<Object> tabela;
    @FXML private Label mensagem;
    @FXML private TextField campoBusca;
    @FXML private String estiloCelula, estiloCelulaVazia, estiloCabecalho, estiloTituloColuna,
            estiloLinha, estiloLinhaSelecionada, estiloAtivo, estiloAnalise, estiloFinalizado,
            estiloAcao, estiloAcaoFoco, estiloEditar, estiloExcluir, estiloErro;
    private List<Object> registros = List.of();
    private Map<String, String> doadores = Map.of();
    private boolean usuarios;
    private boolean erroCarga;
    private static final String EDITAR = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25z M20.71 7.04a1 1 0 0 0 0-1.41l-2.34-2.34a1 1 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String EXCLUIR = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12z M8 9h2v10H8z M14 9h2v10h-2z M15.5 4l-1-1h-5l-1 1H5v2h14V4z";
    private static final String VER = "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5C21.27 7.61 17 4.5 12 4.5z M12 17a5 5 0 1 1 0-10 5 5 0 0 1 0 10z M12 9a3 3 0 1 0 0 6 3 3 0 0 0 0-6z";

    @FXML private void initialize() {
        usuarios = "usuarios".equals(raiz.getUserData());
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setFixedCellSize(62);
        tabela.setRowFactory(tv -> new TableRow<>() {
            { selectedProperty().addListener((o, a, b) -> atualizarEstilo()); }
            private void atualizarEstilo() {
                setStyle(isEmpty() ? estiloCelulaVazia : isSelected() ? estiloLinhaSelecionada : estiloLinha);
            }
            @Override protected void updateItem(Object item, boolean vazio) {
                super.updateItem(item, vazio);
                atualizarEstilo();
            }
        });
        tabela.setPlaceholder(new Label("Nenhum cadastro encontrado."));
        colunaFoto();
        if (usuarios) {
            coluna("Nome", 115, item -> ((Usuario)item).getNome());
            coluna("E-mail", 220, item -> ((Usuario)item).getEmail());
            coluna("Telefone", 145, item -> ((Usuario)item).getTelefone());
            coluna("Acesso", 105, item -> acesso((Usuario)item));
            colunaStatus();
        } else {
            coluna("Categoria", 125, item -> ((Doacao)item).categoria());
            coluna("Doador", 180, item -> doador((Doacao)item));
            coluna("Localização", 160, item -> ((Doacao)item).localizacao());
            colunaStatus();
        }
        colunaAcoes();
        tabela.setSkin(new javafx.scene.control.skin.TableViewSkin<>(tabela) {
            @Override protected void layoutChildren(double x, double y, double largura, double altura) {
                super.layoutChildren(x, y, largura, altura);
                estilizarCabecalho();
            }
        });
        estilizarCabecalho();
        campoBusca.textProperty().addListener((obs, antes, depois) -> filtrar());
        atualizar();
    }

    private void coluna(String titulo, double largura, Function<Object, String> valor) {
        TableColumn<Object, String> coluna = new TableColumn<>(titulo);
        coluna.setPrefWidth(largura);
        coluna.setCellValueFactory(dados -> new ReadOnlyStringWrapper(valor.apply(dados.getValue())));
        coluna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String texto, boolean vazio) {
                super.updateItem(texto, vazio);
                setStyle(vazio ? estiloCelulaVazia : estiloCelula);
                setText(vazio ? null : texto);
                setTooltip(vazio || texto == null ? null : new Tooltip(texto));
            }
        });
        tabela.getColumns().add(coluna);
    }

    private void colunaFoto() {
        TableColumn<Object, Object> coluna = new TableColumn<>(usuarios ? "Foto" : "Item");
        coluna.setPrefWidth(74); coluna.setMinWidth(65); coluna.setMaxWidth(85); coluna.setSortable(false);
        coluna.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue()));
        coluna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Object item, boolean vazio) {
                super.updateItem(item, vazio); setText(null); setGraphic(vazio ? null : foto(item));
                setStyle(vazio ? estiloCelulaVazia : estiloCelula);
            }
        });
        tabela.getColumns().add(coluna);
    }

    private Node foto(Object item) {
        List<Path> caminhos = new ArrayList<>();
        if (item instanceof Usuario u) {
            try { caminhos.add(ArquivoFotoPerfil.caminho(u.getCpfCnpj())); } catch (IllegalArgumentException ignored) {}
        } else if (item instanceof Doacao d) {
            for (String caminho : d.fotos()) {
                try { caminhos.add(Path.of(caminho)); } catch (InvalidPathException ignored) {}
            }
        }
        Image imagem = null;
        for (Path caminho : caminhos) {
            if (!Files.isRegularFile(caminho)) continue;
            Image tentativa = new Image(caminho.toUri().toString(), 40, 40, true, true);
            if (!tentativa.isError()) { imagem = tentativa; break; }
        }
        boolean imagemPadrao = imagem == null;
        if (imagemPadrao) imagem = new Image(Objects.requireNonNull(getClass().getResource("/assets/icons/icone_usuario.png")).toExternalForm(), 40, 40, true, true);
        ImageView view = new ImageView(imagem);
        if (imagemPadrao) view.setEffect(new javafx.scene.effect.ColorAdjust(0, -1, -1, 0));
        view.setFitWidth(40); view.setFitHeight(40); view.setPreserveRatio(true);
        view.setAccessibleText(item instanceof Usuario u ? "Foto de " + u.getNome() : "Foto do item");
        return view;
    }

    private void colunaStatus() {
        TableColumn<Object, String> coluna = new TableColumn<>("Status");
        coluna.setPrefWidth(125);
        coluna.setCellValueFactory(d -> new ReadOnlyStringWrapper(usuarios ? "Ativo" : ResumoAdministrativo.status(((Doacao)d.getValue()).status())));
        coluna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String status, boolean vazio) {
                super.updateItem(status, vazio);
                setText(vazio ? null : status);
                setStyle(vazio ? estiloCelulaVazia : switch(status) {
                    case "Ativo", "Disponível" -> estiloAtivo;
                    case "Em análise", "Reservada", "Solicitada" -> estiloAnalise;
                    default -> estiloFinalizado;
                });
            }
        });
        tabela.getColumns().add(coluna);
    }

    private void colunaAcoes() {
        TableColumn<Object, Object> coluna = new TableColumn<>("Ações");
        coluna.setPrefWidth(125); coluna.setMinWidth(100); coluna.setSortable(false);
        coluna.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue()));
        coluna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Object item, boolean vazio) {
                super.updateItem(item, vazio); setText(null); setGraphic(null);
                setStyle(vazio ? estiloCelulaVazia : estiloCelula);
                if (vazio) return;
                if (item instanceof Doacao d && ResumoAdministrativo.status(d.status()).equals("Finalizada")) { setText("—"); return; }
                HBox acoes = new HBox(8);
                acoes.setAlignment(Pos.CENTER);
                if (item instanceof Usuario u) {
                    acoes.getChildren().addAll(botao("Editar usuário", EDITAR, "editar", () -> editarUsuario(u)),
                            botao("Excluir usuário", EXCLUIR, "excluir", () -> excluirUsuario(u)));
                } else {
                    Doacao d = (Doacao)item;
                    acoes.getChildren().addAll(botao("Visualizar doação", VER, "editar", () -> visualizar(d)),
                            botao("Editar doação", EDITAR, "editar", () -> editarDoacao(d)));
                }
                setGraphic(acoes);
            }
        });
        tabela.getColumns().add(coluna);
    }

    private Button botao(String nome, String caminho, String estilo, Runnable acao) {
        SVGPath icone = new SVGPath(); icone.setContent(caminho); icone.getStyleClass().add(estilo);
        icone.setStyle("excluir".equals(estilo) ? estiloExcluir : estiloEditar);
        Button botao = new Button(); botao.setGraphic(icone); botao.setAccessibleText(nome);
        botao.setTooltip(new Tooltip(nome)); botao.getStyleClass().add("acao-tabela");
        botao.setStyle(estiloAcao);
        javafx.beans.InvalidationListener foco = obs -> botao.setStyle(
                botao.isHover() || botao.isFocused() ? estiloAcaoFoco : estiloAcao);
        botao.hoverProperty().addListener(foco);
        botao.focusedProperty().addListener(foco);
        botao.setOnAction(e -> acao.run()); return botao;
    }

    private String acesso(Usuario u) {
        return switch (u.getTipoCadastro().trim().toLowerCase(Locale.ROOT)) {
            case "admin", "administrador", "useradmin" -> "Admin";
            default -> "Comum";
        };
    }
    private String doador(Doacao d) { return doadores.getOrDefault(d.doador(), "Não identificado"); }

    @FXML private void atualizar() {
        try {
            erroCarga = false;
            List<Usuario> listaUsuarios = ControladorArquivoUsuario.lerUsuarios();
            Map<String, String> nomes = new HashMap<>();
            listaUsuarios.forEach(u -> nomes.put(u.getCpfCnpj(), u.getNome()));
            doadores = nomes;
            registros = new ArrayList<>(usuarios ? listaUsuarios : ControladorArquivoDoacao.lerDoacoes());
            filtrar();
        } catch (IOException erro) {
            erroCarga = true; registros = List.of(); tabela.getItems().clear();
            mensagem.setText("Não foi possível carregar os cadastros. " + erro.getMessage());
            mensagem.setVisible(true); mensagem.setManaged(true);
        }
    }

    private void filtrar() {
        if (erroCarga) return;
        String busca = ResumoAdministrativo.normalizar(campoBusca.getText());
        tabela.getItems().setAll(registros.stream().filter(item -> {
            String texto = item instanceof Usuario u ? u.getNome() + " " + u.getEmail() + " " + u.getTelefone()
                    : ((Doacao)item).categoria() + " " + doador((Doacao)item) + " " + ResumoAdministrativo.status(((Doacao)item).status());
            return ResumoAdministrativo.normalizar(texto).contains(busca);
        }).toList());
        mensagem.setText(tabela.getItems().isEmpty() ? "Nenhum cadastro encontrado." : "");
        mensagem.setVisible(!mensagem.getText().isEmpty()); mensagem.setManaged(mensagem.isVisible());
    }

    @FXML private void onNovoClick() {
        try {
            if (usuarios) {
                ControladorDeCena.<ControladorTelaCadastroCliente>trocarCena("tela-cadastro-usuario.fxml",
                        ControladorTelaCadastroCliente::habilitarCadastroAdministrativo);
            } else {
                ControladorDeCena.trocarCena("tela-cadastro-recurso.fxml");
            }
        } catch (IOException | IllegalArgumentException erro) { erro(erro.getMessage()); }
    }

    private void editarUsuario(Usuario original) {
        Map<String, TextField> campos = new LinkedHashMap<>();
        campos.put("Nome", new TextField(original == null ? "" : original.getNome()));
        campos.put("E-mail", new TextField(original == null ? "" : original.getEmail()));
        campos.put("Telefone", new TextField(original == null ? "" : original.getTelefone()));
        campos.put("CPF/CNPJ", new TextField(original == null ? "" : original.getCpfCnpj()));
        campos.put("Cidade", new TextField(original == null ? "" : original.getCidade()));
        CamposCadastroUsuario.configurar(campos.get("Nome"), campos.get("Cidade"), campos.get("Telefone"));
        campos.get("CPF/CNPJ").setEditable(original == null);
        PasswordField senha = new PasswordField();
        senha.setPromptText(original == null ? "Senha" : "Deixe vazio para manter a senha");
        campos.put("Senha", senha);
        ComboBox<String> tipo = new ComboBox<>(); tipo.getItems().setAll("pf", "pj");
        tipo.setValue(original == null ? "pf" : original.getTipo());
        GridPane form = formulario(campos); form.addRow(campos.size(), new Label("Tipo de pessoa"), tipo);
        dialogo(original == null ? "Novo usuário" : "Editar usuário", form, () -> {
            String email = campos.get("E-mail").getText().trim();
            if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Informe um e-mail válido.");
            Usuario novo = new Usuario(campos.get("Nome").getText().trim(), email,
                    campos.get("Telefone").getText().trim(), campos.get("CPF/CNPJ").getText().trim(),
                    original != null && senha.getText().isEmpty() ? original.getSenha() : senha.getText(), tipo.getValue(),
                    original == null ? "usercomum" : original.getTipoCadastro(), campos.get("Cidade").getText().trim());
            ArquivoAdministrativo.salvarUsuario(original, novo);
        });
    }

    private void excluirUsuario(Usuario usuario) {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Excluir o cadastro de " + usuario.getNome() + "? As doações já cadastradas serão mantidas.", ButtonType.CANCEL, ButtonType.OK);
        confirmacao.initOwner(raiz.getScene().getWindow()); confirmacao.setHeaderText("Excluir usuário");
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try { ArquivoAdministrativo.excluirUsuario(usuario); atualizar(); }
        catch (IOException | IllegalArgumentException ex) { erro(ex.getMessage()); }
    }

    private void visualizar(Doacao d) {
        try {
            ControladorDeCena.<ControladorTelaAnaliseDoacao>trocarCena("tela-admin-analise-doacao.fxml",
                    controller -> controller.definirDoacao(d));
        } catch (IOException | IllegalArgumentException e) { erro(e.getMessage()); }
    }
    private void editarDoacao(Doacao original) {
        Map<String, TextField> campos = new LinkedHashMap<>();
        campos.put("Categoria", new TextField(original.categoria()));
        campos.put("Descrição", new TextField(original.descricao()));
        campos.put("Quantidade", new TextField(String.valueOf(original.quantidade())));
        campos.put("Cidade", new TextField(original.cidade()));
        campos.put("UF", new TextField(original.estadoEndereco()));
        ComboBox<String> status = new ComboBox<>();
        status.getItems().setAll("Disponível", "Em análise", "Solicitada", "Reservada", "Finalizada", "Recusada");
        status.setValue(ResumoAdministrativo.status(original.status()));
        GridPane form = formulario(campos); form.addRow(campos.size(), new Label("Status"), status);
        dialogo("Editar doação", form, () -> {
            int quantidade;
            try { quantidade = Integer.parseInt(campos.get("Quantidade").getText().trim()); }
            catch (NumberFormatException e) { throw new IllegalArgumentException("Informe uma quantidade inteira maior que zero."); }
            Doacao nova = new Doacao(original.id(), campos.get("Descrição").getText().trim(),
                    campos.get("Categoria").getText().trim(), status.getValue(), quantidade, original.estadoItem(),
                    campos.get("UF").getText().trim(), campos.get("Cidade").getText().trim(), original.endereco(),
                    original.contato(), original.fotos(), original.doador());
            ArquivoAdministrativo.salvarDoacao(original, nova);
        });
    }

    private GridPane formulario(Map<String, TextField> campos) {
        GridPane form = new GridPane(); form.setHgap(12); form.setVgap(12);
        int linha = 0;
        for (var campo : campos.entrySet()) {
            Label rotulo = new Label(campo.getKey()); rotulo.setLabelFor(campo.getValue());
            campo.getValue().setPrefWidth(320); form.addRow(linha++, rotulo, campo.getValue());
        }
        return form;
    }
    @FunctionalInterface private interface Salvar { void executar() throws IOException; }
    private void dialogo(String titulo, GridPane form, Salvar salvar) {
        Dialog<Void> dialogo = new Dialog<>(); dialogo.setTitle(titulo); dialogo.initOwner(raiz.getScene().getWindow());
        Label falha = new Label(); falha.setWrapText(true); falha.setMaxWidth(430); falha.setStyle(estiloErro);
        dialogo.getDialogPane().setContent(new VBox(12, form, falha));
        ButtonType confirmar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, confirmar);
        Node botaoCancelar = dialogo.getDialogPane().lookupButton(ButtonType.CANCEL);
        Node botaoSalvar = dialogo.getDialogPane().lookupButton(confirmar);
        botaoCancelar.setStyle("-fx-background-color: white; -fx-text-fill: #5D5D5D; -fx-border-color: #5D5D5D; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 9 18; -fx-cursor: hand;");
        botaoSalvar.setStyle("-fx-background-color: #1AA20D; -fx-text-fill: white; -fx-background-radius: 10; -fx-border-radius: 10; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 9 18; -fx-cursor: hand;");
        botaoSalvar.addEventFilter(ActionEvent.ACTION, evento -> {
            try { salvar.executar(); atualizar(); }
            catch (IOException | IllegalArgumentException ex) { evento.consume(); falha.setText(ex.getMessage()); }
        });
        dialogo.showAndWait();
    }
    private void erro(String texto) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, texto); alerta.setHeaderText(null);
        alerta.initOwner(raiz.getScene().getWindow()); alerta.showAndWait();
    }

    private void estilizarCabecalho() {
        for (Node node : tabela.lookupAll(".column-header")) node.setStyle(estiloCabecalho);
        for (Node node : tabela.lookupAll(".filler")) node.setStyle(estiloCabecalho);
        for (Node node : tabela.lookupAll(".column-header .label")) node.setStyle(estiloTituloColuna);
    }
}
