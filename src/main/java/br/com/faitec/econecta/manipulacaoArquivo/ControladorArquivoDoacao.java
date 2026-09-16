package br.com.faitec.econecta.manipulacaoArquivo;

import br.com.faitec.econecta.cadastros.RascunhoDoacao;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class ControladorArquivoDoacao {
    public static void salvarDoacao(RascunhoDoacao doacao) throws IOException {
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
            // id;descrição;categoria;status;quantidade;estado do item;estado/UF;cidade;endereço;contato;fotos
            // Caminhos das fotos separados por |. Quebras de linha e separadores usam escape.
            String caminhos = String.join("|", copiadas.stream()
                    .map(p -> p.toString().replace('\\', '/')).toList());
            String[] campos = {doacao.id, doacao.descricao, doacao.categoria, doacao.status,
                    doacao.quantidade, doacao.estadoItem, doacao.estadoEndereco, doacao.cidade,
                    doacao.endereco, doacao.contato, caminhos};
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
            // Mantém as fotos do rascunho e desfaz somente as cópias desta tentativa.
            for (Path foto : copiadas) {
                try { Files.deleteIfExists(foto); } catch (IOException limpeza) { erro.addSuppressed(limpeza); }
            }
            throw erro;
        }
    }
}