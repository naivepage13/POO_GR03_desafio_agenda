package estoque;

import estoque.dao.Conexao;
import estoque.visao.JanelaPrincipal;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Não foi possível preparar o banco: " + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}
