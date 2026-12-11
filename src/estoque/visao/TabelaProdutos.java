package estoque.visao;

import estoque.modelo.Produto;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class TabelaProdutos extends AbstractTableModel {

    private static final String[] COLUNAS = {"Código", "Nome", "Quantidade"};

    private List<Produto> produtos = new ArrayList<>();

    public void setProdutos(List<Produto> produtos) {
        this.produtos = produtos;
        fireTableDataChanged();
    }

    public Produto getProduto(int linha) {
        return produtos.get(linha);
    }

    @Override
    public int getRowCount() {
        return produtos.size();
    }

    @Override
    public int getColumnCount() {
        return COLUNAS.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return COLUNAS[coluna];
    }

    @Override
    public Class<?> getColumnClass(int coluna) {
        return coluna == 1 ? String.class : Integer.class;
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Produto p = produtos.get(linha);
        switch (coluna) {
            case 0:
                return p.getCodigo();
            case 1:
                return p.getNome();
            default:
                return p.getQuantidade();
        }
    }
}
