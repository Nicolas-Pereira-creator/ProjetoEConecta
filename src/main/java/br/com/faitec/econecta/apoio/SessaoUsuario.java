package br.com.faitec.econecta.apoio;

import br.com.faitec.econecta.cadastros.Usuario;

public class SessaoUsuario {
    private static Usuario usuario;

    public static void entrar(Usuario usuarioLogado) {
        usuario = usuarioLogado;
    }

    public static String identificador() {
        return usuario == null ? "" : usuario.getCpfCnpj();
    }

    public static boolean administrador() {
        if (usuario == null || usuario.getTipoCadastro() == null) return false;
        return switch (usuario.getTipoCadastro().trim().toLowerCase(java.util.Locale.ROOT)) {
            case "admin", "administrador", "useradmin" -> true;
            default -> false;
        };
    }

    public static String telaInicial() {
        return administrador() ? "tela-admin-home.fxml" : "tela-homepage.fxml";
    }
}
