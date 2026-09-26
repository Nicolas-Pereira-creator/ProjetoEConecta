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

    public static synchronized Properties criar(Doacao doacao) throws IOException {
        doacao = doacaoAtual(doacao.id());
        if (!"Disponível".equals(doacao.status()))
            throw new IllegalArgumentException("Esta doação não está mais disponível.");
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
        try {
            ControladorArquivoDoacao.atualizarStatus(doacao.id(), "Solicitada");
        } catch (IOException | RuntimeException erro) {
            try { Files.deleteIfExists(arquivo); } catch (IOException limpeza) { erro.addSuppressed(limpeza); }
            throw erro;
        }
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
                .filter(ControladorArquivoSolicitacao::ativa)
                .findFirst();
    }

    public static Optional<Properties> buscarPorDoacaoESolicitante(String doacaoId, String solicitante) throws IOException {
        return listar().stream()
                .filter(p -> doacaoId.equals(p.getProperty("doacaoId")))
                .filter(p -> solicitante.equals(p.getProperty("solicitante")))
                .filter(ControladorArquivoSolicitacao::ativa)
                .findFirst();
    }

    public static void atualizarStatus(Properties pedido, String status) throws IOException {
        pedido.setProperty("status", status);
        pedido.setProperty("atualizadaEm", Instant.now().toString());
        gravarPedido(pedido);
    }

    public static synchronized void aprovar(Properties pedido) throws IOException {
        avaliar(pedido, true);
    }

    public static synchronized void recusar(Properties pedido) throws IOException {
        avaliar(pedido, false);
    }

    public enum AcaoEntrega {
        FINALIZAR, CANCELAR_RESERVA, CANCELAR_DOACAO, DISPONIBILIZAR
    }

    private static boolean ativa(Properties pedido) {
        return List.of("Solicitada", "Aceita").contains(pedido.getProperty("status", ""));
    }

    private static Doacao doacaoAtual(String id) throws IOException {
        return ControladorArquivoDoacao.lerDoacoes().stream().filter(d -> id.equals(d.id())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Doação não encontrada."));
    }

    private static void exigirDoador(Doacao doacao) {
        if (SessaoUsuario.identificador().isBlank() || !SessaoUsuario.identificador().equals(doacao.doador()))
            throw new IllegalArgumentException("Somente quem publicou a doação pode atualizar a entrega.");
    }

    private static void avaliar(Properties recebido, boolean aprovar) throws IOException {
        Doacao doacao = doacaoAtual(recebido.getProperty("doacaoId"));
        exigirDoador(doacao);
        Properties pedido = buscarPorDoacao(doacao.id()).orElseThrow(
                () -> new IllegalArgumentException("Solicitação encerrada. Atualize a lista."));
        if (!"Solicitada".equals(doacao.status()) || !"Solicitada".equals(pedido.getProperty("status"))
                || !pedido.getProperty("id").equals(recebido.getProperty("id")))
            throw new IllegalArgumentException("Esta solicitação já foi alterada. Atualize a lista.");
        alterarVinculados(doacao, aprovar ? "Reservada" : "Disponível", pedido,
                aprovar ? "Aceita" : "Recusada", "");
    }

    public static synchronized void atualizarEntrega(String id, String statusEsperado,
                                                      AcaoEntrega acao, String motivo) throws IOException {
        Doacao doacao = doacaoAtual(id);
        exigirDoador(doacao);
        if (!doacao.status().equals(statusEsperado))
            throw new IllegalArgumentException("O status foi alterado. Atualize a lista antes de continuar.");
        String destino = switch (acao) {
            case FINALIZAR -> "Reservada".equals(doacao.status()) ? "Finalizada" : null;
            case CANCELAR_RESERVA -> "Reservada".equals(doacao.status()) ? "Disponível" : null;
            case CANCELAR_DOACAO -> List.of("Disponível", "Solicitada", "Reservada").contains(doacao.status()) ? "Cancelada" : null;
            case DISPONIBILIZAR -> "Cancelada".equals(doacao.status()) ? "Disponível" : null;
        };
        if (destino == null) throw new IllegalArgumentException("Esta ação não é permitida no status atual.");
        if ((acao == AcaoEntrega.CANCELAR_RESERVA || acao == AcaoEntrega.CANCELAR_DOACAO)
                && (motivo == null || motivo.isBlank()))
            throw new IllegalArgumentException("Informe o motivo do cancelamento.");
        Properties pedido = buscarPorDoacao(id).orElse(null);
        if ("Reservada".equals(doacao.status()) && (pedido == null || !"Aceita".equals(pedido.getProperty("status"))))
            throw new IllegalArgumentException("A solicitação aprovada não foi encontrada. Verifique o cadastro.");
        alterarVinculados(doacao, destino, pedido,
                acao == AcaoEntrega.FINALIZAR ? "Finalizada" : "Cancelada", motivo == null ? "" : motivo.trim());
    }

    private static void alterarVinculados(Doacao doacao, String destino, Properties pedido,
                                          String statusPedido, String motivo) throws IOException {
        Properties anterior = pedido == null ? null : (Properties) pedido.clone();
        if (pedido != null) {
            pedido.setProperty("motivoEncerramento", motivo);
            atualizarStatus(pedido, statusPedido);
        }
        try {
            ControladorArquivoDoacao.atualizarStatus(doacao.id(), destino);
        } catch (IOException | RuntimeException erro) {
            if (anterior != null) {
                try { gravarPedido(anterior); } catch (IOException restauracao) { erro.addSuppressed(restauracao); }
            }
            throw erro;
        }
    }

    private static void gravarPedido(Properties pedido) throws IOException {
        Path destino = arquivo(pedido);
        Path temporario = Files.createTempFile(PASTA, "pedido-", ".tmp");
        try {
            try (var saida = Files.newOutputStream(temporario)) { pedido.store(saida, "Solicitacao de doacao"); }
            try {
                Files.move(temporario, destino, java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(temporario, destino, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(temporario); }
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
