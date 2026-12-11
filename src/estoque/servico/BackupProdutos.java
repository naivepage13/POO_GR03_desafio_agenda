package estoque.servico;

import estoque.modelo.Produto;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class BackupProdutos {

    public void salvar(List<Produto> produtos, File destino) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(destino.toPath(), StandardCharsets.UTF_8)) {
            w.write("codigo;nome;quantidade");
            w.newLine();
            for (Produto p : produtos) {
                w.write(p.getCodigo() + ";" + p.getNome().replace(';', ',') + ";" + p.getQuantidade());
                w.newLine();
            }
        }
    }
}
