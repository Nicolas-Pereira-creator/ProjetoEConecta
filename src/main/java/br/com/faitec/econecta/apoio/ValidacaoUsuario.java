package br.com.faitec.econecta.apoio;

import br.com.faitec.econecta.cadastros.Usuario;
import java.util.List;

public final class ValidacaoUsuario {
    private ValidacaoUsuario() {}

    public static void validar(Usuario usuario, List<Usuario> existentes, int indiceIgnorado) {
        validarTexto(usuario.getNome(), "Nome", 4, 15);
        validarTexto(usuario.getCidade(), "Cidade", 5, Integer.MAX_VALUE);
        String email = usuario.getEmail();
        if (email == null || !email.matches("[^\\s@;]+@[^\\s@;]+\\.[^\\s@;]+"))
            throw new IllegalArgumentException("Informe um e-mail válido.");
        for (int i = 0; i < existentes.size(); i++) {
            if (i == indiceIgnorado) continue;
            if (existentes.get(i).getEmail().trim().equalsIgnoreCase(email.trim()))
                throw new IllegalArgumentException("Este e-mail já está cadastrado para outro usuário.");
            if (!normalizarDocumento(usuario.getCpfCnpj()).isEmpty()
                    && normalizarDocumento(existentes.get(i).getCpfCnpj())
                            .equalsIgnoreCase(normalizarDocumento(usuario.getCpfCnpj())))
                throw new IllegalArgumentException("Este CPF/CNPJ já está cadastrado para outro usuário.");
        }
        if (usuario.getTelefone() == null || !usuario.getTelefone().matches("\\([0-9]{2}\\) [0-9]{9}"))
            throw new IllegalArgumentException("Informe o telefone completo no formato (00) 000000000.");
        if (!"pj".equalsIgnoreCase(usuario.getTipo()) && !cpfValido(usuario.getCpfCnpj()))
            throw new IllegalArgumentException("CPF inválido. Verifique os 11 dígitos informados.");
        if (usuario.getSenha() == null || usuario.getSenha().codePointCount(0, usuario.getSenha().length()) < 5
                || usuario.getSenha().isBlank())
            throw new IllegalArgumentException("A senha deve conter no mínimo 5 caracteres.");
    }

    private static String normalizarDocumento(String documento) {
        return documento == null ? "" : documento.replaceAll("[.\\-/\\s]", "");
    }

    private static void validarTexto(String texto, String campo, int minimo, int maximo) {
        long letras = texto == null ? 0 : texto.codePoints().filter(Character::isLetter).count();
        if (texto == null || !texto.matches("[\\p{L} ]+") || letras < minimo || letras > maximo) {
            throw new IllegalArgumentException(campo + " deve conter apenas letras e espaços, com "
                    + (maximo == Integer.MAX_VALUE ? "no mínimo " + minimo : "entre " + minimo + " e " + maximo) + " letras.");
        }
    }

    public static boolean cpfValido(String valor) {
        if (valor == null || !valor.matches("(?:[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2})")) return false;
        String cpf = valor.replace(".", "").replace("-", "");
        if (cpf.chars().distinct().count() == 1) return false;
        for (int tamanho = 9; tamanho <= 10; tamanho++) {
            int soma = 0;
            for (int i = 0; i < tamanho; i++) soma += (cpf.charAt(i) - '0') * (tamanho + 1 - i);
            int digito = 11 - soma % 11;
            if (digito >= 10) digito = 0;
            if (digito != cpf.charAt(tamanho) - '0') return false;
        }
        return true;
    }
}
