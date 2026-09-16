package br.com.faitec.econecta.controladorTela;

import br.com.faitec.econecta.manipulacaoArquivo.ArquivoFotoPerfil;
import com.github.sarxos.webcam.Webcam;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.io.ByteArrayInputStream;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Abre a câmera somente quando solicitado e libera o dispositivo ao fechar. */
public class CapturaFotoCamera {
    private static final Object ACESSO_CAMERA = new Object();
    public static Optional<byte[]> abrir(Window janela) {
        Dialog<byte[]> dialogo = new Dialog<>();
        dialogo.initOwner(janela);
        dialogo.setTitle("Tirar foto de perfil");
        ButtonType capturar = new ButtonType("Usar esta foto", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(capturar, ButtonType.CANCEL);
        Button botaoCapturar = (Button) dialogo.getDialogPane().lookupButton(capturar);
        botaoCapturar.setDisable(true);
        ImageView previa = new ImageView();
        previa.setFitWidth(480);
        previa.setFitHeight(360);
        previa.setPreserveRatio(true);
        Label status = new Label("Abrindo câmera…");
        status.setWrapText(true);
        status.setMaxWidth(480);
        VBox conteudo = new VBox(12, previa, status);
        conteudo.setAlignment(Pos.CENTER);
        conteudo.setPrefSize(500, 390);
        dialogo.getDialogPane().setContent(conteudo);
        AtomicBoolean fechado = new AtomicBoolean();
        AtomicBoolean atualizacaoPendente = new AtomicBoolean();
        AtomicReference<byte[]> fotoAtual = new AtomicReference<>();
        dialogo.setResultConverter(botao -> botao == capturar ? fotoAtual.get() : null);
        dialogo.setOnHidden(evento -> fechado.set(true));
        Thread captura = new Thread(() -> {
            synchronized (ACESSO_CAMERA) {
            Webcam camera = null;
            try {
                camera = Webcam.getDefault(10, TimeUnit.SECONDS);
                if (fechado.get()) return;
                if (camera == null) throw new IllegalStateException("Nenhuma câmera encontrada. Conecte uma câmera ou escolha um arquivo.");
                if (!camera.open()) throw new IllegalStateException("Não foi possível abrir a câmera. Verifique as permissões e se outro programa está usando o dispositivo.");
                while (!fechado.get()) {
                    byte[] foto = ArquivoFotoPerfil.converterPng(camera.getImage());
                    if (atualizacaoPendente.compareAndSet(false, true)) {
                        Platform.runLater(() -> {
                            try {
                                if (!fechado.get()) {
                                    previa.setImage(new Image(new ByteArrayInputStream(foto)));
                                    fotoAtual.set(foto);
                                    status.setText("Posicione-se e clique em Usar esta foto.");
                                    botaoCapturar.setDisable(false);
                                }
                            } finally {
                                atualizacaoPendente.set(false);
                            }
                        });
                    }
                    Thread.sleep(100);
                }
            } catch (Exception | LinkageError erro) {
                Platform.runLater(() -> {
                    if (!fechado.get()) {
                        botaoCapturar.setDisable(true);
                        status.setText("Não foi possível usar a câmera. Verifique o dispositivo e as permissões. Você também pode escolher uma foto do computador.");
                    }
                });
            } finally {
                if (camera != null && camera.isOpen()) camera.close();
            }
            }
        }, "captura-foto-perfil");
        captura.setDaemon(true);
        dialogo.setOnShown(evento -> captura.start());
        try {
            return dialogo.showAndWait();
        } finally {
            fechado.set(true);
            captura.interrupt();
        }
    }
}
