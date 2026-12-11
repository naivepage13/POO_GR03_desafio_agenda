package estoque.servico;

import estoque.dao.ProdutoDao;
import estoque.modelo.Produto;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class EstoqueService {

    private final ProdutoDao dao = new ProdutoDao();
    private final BackupProdutos backup = new BackupProdutos();

    public void cadastrar(String nome, int quantidade) throws SQLException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }
        validarQuantidade(quantidade);
        dao.incluir(new Produto(nome.trim(), quantidade));
    }

    public void atualizarQuantidade(int codigo, int quantidade) throws SQLException {
        validarQuantidade(quantidade);
        if (!dao.atualizarQuantidade(codigo, quantidade)) {
            throw new IllegalArgumentException("Produto " + codigo + " não encontrado.");
        }
    }

    public void excluir(int codigo) throws SQLException {
        if (!dao.excluir(codigo)) {
            throw new IllegalArgumentException("Produto " + codigo + " não encontrado.");
        }
    }

    public List<Produto> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public List<Produto> listarEstoqueBaixo() throws SQLException {
        return dao.listarEstoqueBaixo();
    }

    public int fazerBackup(File destino) throws SQLException, IOException {
        List<Produto> produtos = dao.listarTodos();
        backup.salvar(produtos, destino);
        return produtos.size();
    }

    private void validarQuantidade(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior ou igual a zero.");
        }
    }
}
