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
}
