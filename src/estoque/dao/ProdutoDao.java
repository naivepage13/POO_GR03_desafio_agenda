package estoque.dao;

import estoque.modelo.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDao {

    public static final int LIMITE_ESTOQUE_BAIXO = 10;

    public void incluir(Produto produto) throws SQLException {
        String sql = "INSERT INTO produto (nome, quantidade) VALUES (?, ?)";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, produto.getNome());
            ps.setInt(2, produto.getQuantidade());
            ps.executeUpdate();
        }
    }

    public boolean atualizarQuantidade(int codigo, int quantidade) throws SQLException {
        String sql = "UPDATE produto SET quantidade = ? WHERE codigo = ?";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, quantidade);
            ps.setInt(2, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluir(int codigo) throws SQLException {
        String sql = "DELETE FROM produto WHERE codigo = ?";
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Produto> listarTodos() throws SQLException {
        return consultar("SELECT codigo, nome, quantidade FROM produto ORDER BY codigo", null);
    }

    public List<Produto> listarEstoqueBaixo() throws SQLException {
        return consultar("SELECT codigo, nome, quantidade FROM produto WHERE quantidade < ? ORDER BY quantidade, codigo",
                LIMITE_ESTOQUE_BAIXO);
    }

    private List<Produto> consultar(String sql, Integer parametro) throws SQLException {
        List<Produto> produtos = new ArrayList<>();
        try (Connection c = Conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produtos.add(new Produto(rs.getInt("codigo"), rs.getString("nome"), rs.getInt("quantidade")));
                }
            }
        }
        return produtos;
    }
}
