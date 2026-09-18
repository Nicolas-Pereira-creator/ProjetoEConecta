package br.com.faitec.econecta.manipulacaoArquivo;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import br.com.faitec.econecta.cadastros.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Grava alterações administrativas mantendo os formatos dos arquivos existentes. */
public final class ArquivoAdministrativo {
    private ArquivoAdministrativo() {}

    public static void salvarUsuario(Usuario anterior, Usuario novo) throws IOException {
        exigirAdmin();
        List<Usuario> usuarios = new ArrayList<>(ControladorArquivoUsuario.lerUsuarios());
        serializar(novo);
        int indice = anterior == null ? -1 : localizarUsuario(usuarios, anterior);
        br.com.faitec.econecta.apoio.ValidacaoUsuario.validar(novo, usuarios, indice);
        for (int i = 0; i < usuarios.size(); i++) {
            if (i == indice) continue;
            Usuario atual = usuarios.get(i);
            if (atual.getCpfCnpj().equals(novo.getCpfCnpj()) || atual.getEmail().equalsIgnoreCase(novo.getEmail())
                    || atual.getNome().equalsIgnoreCase(novo.getNome()))
                throw new IllegalArgumentException("Já existe um usuário com esse nome, e-mail ou CPF/CNPJ.");
        }
        if (indice < 0) usuarios.add(novo); else usuarios.set(indice, novo);
        gravar(Path.of("usuarios.txt"), usuarios.stream().map(ArquivoAdministrativo::serializar).toList());
        if (anterior != null && anterior.getCpfCnpj().equals(SessaoUsuario.identificador())) SessaoUsuario.entrar(novo);
    }

    public static void excluirUsuario(Usuario usuario) throws IOException {
        exigirAdmin();
        if (usuario.getCpfCnpj().equals(SessaoUsuario.identificador()))
            throw new IllegalArgumentException("Você não pode excluir a conta que está usando.");
        List<Usuario> usuarios = new ArrayList<>(ControladorArquivoUsuario.lerUsuarios());
        usuarios.remove(localizarUsuario(usuarios, usuario));
        gravar(Path.of("usuarios.txt"), usuarios.stream().map(ArquivoAdministrativo::serializar).toList());
    }

    private static int localizarUsuario(List<Usuario> usuarios, Usuario anterior) throws IOException {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getCpfCnpj().equals(anterior.getCpfCnpj())) {
                if (!serializar(usuarios.get(i)).equals(serializar(anterior))) break;
                return i;
            }
        }
        throw new IOException("O cadastro foi alterado. Atualize a lista e tente novamente.");
    }

    public static void salvarDoacao(Doacao anterior, Doacao nova) throws IOException {
        exigirAdmin();
        if (nova.quantidade() <= 0 || nova.categoria().isBlank() || nova.descricao().isBlank()
                || nova.cidade().isBlank() || nova.estadoEndereco().isBlank())
            throw new IllegalArgumentException("Preencha os campos e informe uma quantidade maior que zero.");
        List<Doacao> doacoes = new ArrayList<>(ControladorArquivoDoacao.lerDoacoes());
        int indice = doacoes.indexOf(anterior);
        if (indice < 0) throw new IOException("A doação foi alterada. Atualize a lista e tente novamente.");
        doacoes.set(indice, nova);
        List<String> linhas = new ArrayList<>();
        for (Doacao d : doacoes) {
            linhas.add(String.join(";", List.of(d.id(), d.descricao(), d.categoria(), d.status(),
                    String.valueOf(d.quantidade()), d.estadoItem(), d.estadoEndereco(), d.cidade(),
                    d.endereco(), d.contato(), String.join("|", d.fotos()), d.doador()).stream()
                    .map(s -> s.replace("\\", "\\\\").replace(";", "\\;").replace("\r", "\\r").replace("\n", "\\n")).toList()));
        }
        gravar(Path.of("doacao.txt"), linhas);
    }

    private static String serializar(Usuario u) {
        List<String> campos = Arrays.asList(u.getNome(), u.getEmail(), u.getTelefone(), u.getCpfCnpj(),
                u.getSenha(), u.getTipo(), u.getTipoCadastro());
        for (String campo : campos) if (campo == null || campo.isBlank() || campo.matches("(?s).*[;\\r\\n].*"))
            throw new IllegalArgumentException("Preencha os campos sem ponto e vírgula ou quebras de linha.");
        String linha = String.join(";", campos);
        // Cadastros antigos continuam legíveis e preservados até serem editados.
        if (u.getCidade().isBlank()) return linha;
        if (u.getCidade().matches("(?s).*[;\\r\\n].*")) throw new IllegalArgumentException("Cidade inválida.");
        return linha + ";" + u.getCidade();
    }

    private static void exigirAdmin() {
        if (!SessaoUsuario.administrador()) throw new IllegalArgumentException("Acesso exclusivo do administrador.");
    }

    private static void gravar(Path destino, List<String> linhas) throws IOException {
        destino = destino.toAbsolutePath();
        Path temporario = Files.createTempFile(destino.getParent(), ".admin-", ".tmp");
        try {
            Files.writeString(temporario, String.join(System.lineSeparator(), linhas) + (linhas.isEmpty() ? "" : System.lineSeparator()));
            try { Files.move(temporario, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException erro) { Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporario); }
    }
}
