package br.com.faitec.econecta.apoio;

import br.com.faitec.econecta.cadastros.Usuario;

public class SessaoUsuario {
    private static Usuario usuario;

    public static void entrar(Usuario usuarioLogado) {
        usuario = usuarioLogado;
    }

    public static void sair() {
        usuario = null;
    }

    public static String identificador() {
        return usuario == null ? "" : usuario.getCpfCnpj();
    }

    public static String telaInicial() {
        return administrador() ? "tela-admin-home.fxml" : "tela-homepage.fxml";
    }

    public static String nome() {
        return usuario == null ? "" : usuario.getNome();
    }
    public static boolean administrador() {
        return usuario != null && ("useradmin".equalsIgnoreCase(usuario.getTipoCadastro())
                || "ADMIN".equalsIgnoreCase(usuario.getTipo())
                || "ADMINISTRADOR".equalsIgnoreCase(usuario.getTipo()));
    }
}
