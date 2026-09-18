package br.com.faitec.econecta.manipulacaoArquivo;

import br.com.faitec.econecta.cadastros.RascunhoDoacao;
import br.com.faitec.econecta.cadastros.Doacao;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class ControladorArquivoDoacao {
    public static synchronized void atualizarStatus(String id, String status) throws IOException {
        Path arquivo = Path.of("doacao.txt").toAbsolutePath();
        List<String> linhas = new ArrayList<>(Files.readAllLines(arquivo));
        boolean encontrada = false;
        for (int i = 0; i < linhas.size(); i++) {
            if (linhas.get(i).isBlank()) continue;
            List<String> campos = separarCampos(linhas.get(i));
            if (!id.equals(campos.getFirst())) continue;
            campos.set(3, status);
            linhas.set(i, String.join(";", campos.stream().map(c -> c.replace("\\", "\\\\")
                    .replace(";", "\\;").replace("\r", "\\r").replace("\n", "\\n")).toList()));
            encontrada = true;
        }
        if (!encontrada) throw new IllegalArgumentException("Doação não encontrada.");
        salvarLinhas(arquivo, linhas);
    }

    public static synchronized void avaliarRecurso(String id, boolean aprovar) throws IOException {
        if (!br.com.faitec.econecta.apoio.SessaoUsuario.administrador()) {
            throw new IllegalArgumentException("Somente administradores podem avaliar recursos.");
        }
        Doacao doacao = lerDoacoes().stream().filter(d -> d.id().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Doação não encontrada."));
        if (!"Em análise".equals(doacao.status())) {
            throw new IllegalArgumentException("Esta doação já foi avaliada. Atualize a lista.");
        }
        Path arquivo = Path.of("doacao.txt").toAbsolutePath();
        List<String> linhas = new ArrayList<>(Files.readAllLines(arquivo));
        for (int i = 0; i < linhas.size(); i++) {
            if (linhas.get(i).isBlank()) continue;
            List<String> campos = separarCampos(linhas.get(i));
            if (!id.equals(campos.getFirst())) continue;
            campos.set(3, aprovar ? "Disponível" : "Recusada");
            linhas.set(i, String.join(";", campos.stream().map(c -> c.replace("\\", "\\\\")
                    .replace(";", "\\;").replace("\r", "\\r").replace("\n", "\\n")).toList()));
        }
        salvarLinhas(arquivo, linhas);
    }

    private static void salvarLinhas(Path arquivo, List<String> linhas) throws IOException {
        Path temporario = Files.createTempFile(arquivo.getParent(), "doacoes-", ".tmp");
        try {
            Files.write(temporario, linhas);
            try {
                Files.move(temporario, arquivo, java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(temporario, arquivo, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    public static List<Doacao> lerDoacoes() throws IOException {
        List<String> linhas;
        try {
            linhas = Files.readAllLines(Path.of("doacao.txt"));
        } catch (java.nio.file.NoSuchFileException e) {
            return List.of();
        }
        List<Doacao> doacoes = new ArrayList<>();
        for (int i = 0; i < linhas.size(); i++) {
            if (linhas.get(i).isBlank()) continue;
            try {
                List<String> c = separarCampos(linhas.get(i));
                if (c.size() != 11 && c.size() != 12) throw new IllegalArgumentException();
                int quantidade = Integer.parseInt(c.get(4));
                if (quantidade <= 0) throw new IllegalArgumentException();
                doacoes.add(new Doacao(c.get(0), c.get(1), c.get(2), c.get(3), quantidade,
                        c.get(5), c.get(6), c.get(7), c.get(8), c.get(9),
                        c.get(10).isBlank() ? List.of() : List.of(c.get(10).split("\\|")),
                        c.size() == 12 ? c.get(11) : ""));
            } catch (IllegalArgumentException e) {
                throw new IOException("Registro inválido na linha " + (i + 1) + " de doacao.txt.", e);
            }
        }
        return doacoes;
    }

    private static List<String> separarCampos(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean escape = false;
        for (char c : linha.toCharArray()) {
            if (escape) {
                campo.append(switch (c) { case 'n' -> '\n'; case 'r' -> '\r';
                    case ';' -> ';'; case '\\' -> '\\'; default -> throw new IllegalArgumentException(); });
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == ';') {
                campos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(c);
            }
        }
        if (escape) throw new IllegalArgumentException();
        campos.add(campo.toString());
        return campos;
    }

    public static void salvarDoacao(RascunhoDoacao doacao) throws IOException {
        String doador = br.com.faitec.econecta.apoio.SessaoUsuario.identificador();
        if (doador.isBlank()) throw new IllegalArgumentException("Entre na sua conta para cadastrar uma doação.");
        doacao.status = "Em análise";
        doacao.validar();
        List<Path> fotos = new ArquivoFotosDoacao().listar();
        if (fotos.isEmpty()) throw new IllegalArgumentException("Adicione pelo menos uma foto da doação.");

        Path pasta = Path.of("dados", "doacoes", doacao.id, "fotos");
        List<Path> copiadas = new ArrayList<>();
        try {
            Files.createDirectories(pasta);
            for (Path foto : fotos) {
                Path destino = pasta.resolve(foto.getFileName());
                Files.copy(foto, destino);
                copiadas.add(destino);
            }

            String caminhos = String.join("|", copiadas.stream()
                    .map(p -> p.toString().replace('\\', '/')).toList());
            String[] campos = {doacao.id, doacao.descricao, doacao.categoria, doacao.status,
                    doacao.quantidade, doacao.estadoItem, doacao.estadoEndereco, doacao.cidade,
                    doacao.endereco, doacao.contato, caminhos, doador};
            List<String> valores = new ArrayList<>();
            for (String campo : campos) {
                valores.add(campo.replace("\\", "\\\\").replace(";", "\\;")
                        .replace("\r", "\\r").replace("\n", "\\n"));
            }
            Path arquivo = Path.of("doacao.txt");
            String separador = "";
            if (Files.exists(arquivo)) {
                String conteudo = Files.readString(arquivo);
                if (!conteudo.isEmpty() && !conteudo.endsWith("\n") && !conteudo.endsWith("\r")) {
                    separador = System.lineSeparator();
                }
            }
            Files.writeString(arquivo, separador + String.join(";", valores) + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException erro) {
            for (Path foto : copiadas) {
                try { Files.deleteIfExists(foto); } catch (IOException limpeza) { erro.addSuppressed(limpeza); }
            }
            throw erro;
        }
    }
}
