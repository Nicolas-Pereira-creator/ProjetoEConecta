package br.com.faitec.econecta.controladorTela;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

final class CamposCadastroUsuario {
    private CamposCadastroUsuario() {}

    static void configurar(TextField nome, TextField cidade, TextField telefone) {
        nome.setTextFormatter(new TextFormatter<String>(mudanca -> {
            String texto = mudanca.getControlNewText();
            return texto.matches("[\\p{L} ]*") && texto.codePoints().filter(Character::isLetter).count() <= 15 ? mudanca : null;
        }));
        cidade.setTextFormatter(new TextFormatter<String>(mudanca -> {
            String texto = mudanca.getControlNewText();
            return texto.matches("[\\p{L} ]*") && texto.codePoints().filter(Character::isLetter).count() <= 5 ? mudanca : null;
        }));
        telefone.setPromptText("(00) 000000000");
        telefone.setTextFormatter(new TextFormatter<String>(mudanca -> {
            if (!mudanca.isContentChange()) return mudanca;
            if (!mudanca.getText().matches("[0-9() ]*")) return null;
            String texto = mudanca.getControlNewText();
            String digitos = texto.replaceAll("[^0-9]", "");
            if (digitos.length() > 11) return null;
            int posicao = Math.min(mudanca.getCaretPosition(), texto.length());
            long antes = texto.substring(0, posicao).chars().filter(Character::isDigit).count();
            if (mudanca.isDeleted() && mudanca.getText().isEmpty()
                    && digitos.equals(mudanca.getControlText().replaceAll("[^0-9]", "")) && antes > 0) {
                int indice = (int) antes - 1;
                digitos = digitos.substring(0, indice) + digitos.substring(indice + 1);
                antes--;
            }
            String formatado = digitos.isEmpty() ? "" : "(" + digitos.substring(0, Math.min(2, digitos.length()))
                    + (digitos.length() >= 2 ? ") " + digitos.substring(2) : "");
            int cursor = 0, vistos = 0;
            while (cursor < formatado.length() && vistos < antes) {
                if (Character.isDigit(formatado.charAt(cursor))) vistos++;
                cursor++;
            }
            while (cursor < formatado.length() && !Character.isDigit(formatado.charAt(cursor))) cursor++;
            mudanca.setRange(0, mudanca.getControlText().length());
            mudanca.setText(formatado);
            mudanca.selectRange(cursor, cursor);
            return mudanca;
        }));
    }
}
