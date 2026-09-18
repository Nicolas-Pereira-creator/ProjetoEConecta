package br.com.faitec.econecta.manipulacaoArquivo;

import br.com.faitec.econecta.apoio.SessaoUsuario;
import br.com.faitec.econecta.cadastros.Doacao;
import br.com.faitec.econecta.cadastros.Usuario;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;

public class ControladorArquivoSolicitacao {
    private static final Path PASTA = Path.of("dados", "solicitacoes");

    public static Properties criar(Doacao doacao) throws IOException {
        String solicitante = SessaoUsuario.identificador();
        if (solicitante.isBlank()) throw new IllegalArgumentException("Entre na sua conta para solicitar.");
        if (solicitante.equals(doacao.doador())) throw new IllegalArgumentException("Você não pode solicitar sua própria doação.");
        if (buscarPorDoacaoESolicitante(doacao.id(), solicitante).isPresent()) {
            throw new IllegalArgumentException("Você já solicitou esta doação.");
        }

        Usuario usuario = ControladorArquivoUsuario.lerUsuarios().stream()
                .filter(u -> solicitante.equals(u.getCpfCnpj()))
                .findFirst()
                .orElse(null);

        Files.createDirectories(PASTA);
        Properties pedido = new Properties();
        pedido.setProperty("id", UUID.randomUUID().toString());
        pedido.setProperty("doacaoId", doacao.id());
        pedido.setProperty("descricao", doacao.descricao());
        pedido.setProperty("categoria", doacao.categoria());
        pedido.setProperty("quantidade", Integer.toString(doacao.quantidade()));
        pedido.setProperty("estadoItem", doacao.estadoItem());
        pedido.setProperty("endereco", doacao.endereco());
        pedido.setProperty("cidade", doacao.cidade());
        pedido.setProperty("uf", doacao.estadoEndereco());
        pedido.setProperty("doador", doacao.doador());
        pedido.setProperty("solicitante", solicitante);
        pedido.setProperty("solicitanteNome", usuario == null ? solicitante : usuario.getNome());
        pedido.setProperty("solicitanteTelefone", usuario == null ? "" : usuario.getTelefone());
        pedido.setProperty("status", "Solicitada");
        pedido.setProperty("criadaEm", Instant.now().toString());
        pedido.setProperty("fotos", String.join("|", doacao.fotos()));

        Path arquivo = arquivo(pedido);
        try (var saida = Files.newOutputStream(arquivo, java.nio.file.StandardOpenOption.CREATE_NEW)) {
            pedido.store(saida, "Solicitacao de doacao");
        } catch (IOException erro) {
            Files.deleteIfExists(arquivo);
            throw erro;
        }
        ControladorArquivoDoacao.atualizarStatus(doacao.id(), "Solicitada");
        return pedido;
    }

    public static List<Properties> listar() throws IOException {
        if (!Files.exists(PASTA)) return List.of();
        try (var arquivos = Files.list(PASTA)) {
            return arquivos.filter(p -> p.toString().endsWith(".properties"))
                    .sorted()
                    .map(ControladorArquivoSolicitacao::ler)
                    .toList();
        }
    }

    public static Optional<Properties> buscarPorDoacao(String doacaoId) throws IOException {
        return listar().stream()
                .filter(p -> doacaoId.equals(p.getProperty("doacaoId")))
                .filter(p -> !"Recusada".equals(p.getProperty("status")))
                .findFirst();
    }

    public static Optional<Properties> buscarPorDoacaoESolicitante(String doacaoId, String solicitante) throws IOException {
        return listar().stream()
                .filter(p -> doacaoId.equals(p.getProperty("doacaoId")))
                .filter(p -> solicitante.equals(p.getProperty("solicitante")))
                .findFirst();
    }

    public static void atualizarStatus(Properties pedido, String status) throws IOException {
        pedido.setProperty("status", status);
        pedido.setProperty("atualizadaEm", Instant.now().toString());
        try (var saida = Files.newOutputStream(arquivo(pedido))) {
            pedido.store(saida, "Solicitacao de doacao");
        }
    }

    public static void aprovar(Properties pedido) throws IOException {
        atualizarStatus(pedido, "Aceita");
        ControladorArquivoDoacao.atualizarStatus(pedido.getProperty("doacaoId"), "Reservada");
    }

    public static void recusar(Properties pedido) throws IOException {
        atualizarStatus(pedido, "Recusada");
        ControladorArquivoDoacao.atualizarStatus(pedido.getProperty("doacaoId"), "Disponível");
    }

    private static Properties ler(Path arquivo) {
        Properties pedido = new Properties();
        try (var entrada = Files.newInputStream(arquivo)) {
            pedido.load(entrada);
            pedido.putIfAbsent("id", arquivo.getFileName().toString().replace(".properties", ""));
        } catch (IOException erro) {
            throw new IllegalArgumentException("Solicitação inválida: " + arquivo.getFileName(), erro);
        }
        return pedido;
    }

    private static Path arquivo(Properties pedido) throws IOException {
        Files.createDirectories(PASTA);
        return PASTA.resolve(pedido.getProperty("id") + ".properties");
    }
}
