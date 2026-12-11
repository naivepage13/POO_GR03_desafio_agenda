package estoque.visao;

import estoque.modelo.Produto;
import estoque.servico.EstoqueService;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class JanelaPrincipal extends JFrame {

    private final EstoqueService service = new EstoqueService();
    private final TabelaProdutos modeloTodos = new TabelaProdutos();
    private final TabelaProdutos modeloBaixo = new TabelaProdutos();

    private final JTextField campoNome = new JTextField(20);
    private final JSpinner campoQuantidade = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
    private final JTable tabelaTodos = new JTable(modeloTodos);
    private final JSpinner novaQuantidade = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));

    public JanelaPrincipal() {
        super("Controle de Estoque");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cadastrar", montarCadastro());
        abas.addTab("Produtos", montarListagem());
        abas.addTab("Estoque baixo", montarEstoqueBaixo());
        abas.addChangeListener(e -> recarregar());
        add(abas);

        setSize(640, 420);
        setLocationRelativeTo(null);
        recarregar();
    }

    private JPanel montarCadastro() {
        JPanel painel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        painel.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1;
        painel.add(campoNome, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        painel.add(new JLabel("Quantidade:"), gbc);
        gbc.gridx = 1;
        painel.add(campoQuantidade, gbc);

        JButton salvar = new JButton("Cadastrar");
        salvar.addActionListener(e -> cadastrar());
        gbc.gridx = 1;
        gbc.gridy = 2;
        painel.add(salvar, gbc);
        return painel;
    }

    private JPanel montarListagem() {
        tabelaTodos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaTodos.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabelaTodos.getSelectedRow();
            if (linha >= 0) {
                novaQuantidade.setValue(modeloTodos.getProduto(linha).getQuantidade());
            }
        });

        JButton atualizar = new JButton("Atualizar quantidade");
        atualizar.addActionListener(e -> atualizarQuantidade());
        JButton excluir = new JButton("Excluir");
        excluir.addActionListener(e -> excluir());
        JButton backup = new JButton("Backup...");
        backup.addActionListener(e -> fazerBackup());

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rodape.add(new JLabel("Nova quantidade:"));
        rodape.add(novaQuantidade);
        rodape.add(atualizar);
        rodape.add(excluir);
        rodape.add(backup);

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(new JScrollPane(tabelaTodos), BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarEstoqueBaixo() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.add(new JLabel(" Produtos com menos de 10 itens em estoque"), BorderLayout.NORTH);
        painel.add(new JScrollPane(new JTable(modeloBaixo)), BorderLayout.CENTER);
        return painel;
    }

    private void cadastrar() {
        try {
            service.cadastrar(campoNome.getText(), (Integer) campoQuantidade.getValue());
            campoNome.setText("");
            campoQuantidade.setValue(0);
            recarregar();
            JOptionPane.showMessageDialog(this, "Produto cadastrado.");
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    private void atualizarQuantidade() {
        Produto p = produtoSelecionado();
        if (p == null) {
            return;
        }
        try {
            service.atualizarQuantidade(p.getCodigo(), (Integer) novaQuantidade.getValue());
            recarregar();
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    private void excluir() {
        Produto p = produtoSelecionado();
        if (p == null) {
            return;
        }
        int opcao = JOptionPane.showConfirmDialog(this, "Excluir o produto \"" + p.getNome() + "\"?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (opcao != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.excluir(p.getCodigo());
            recarregar();
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    private void fazerBackup() {
        JFileChooser escolha = new JFileChooser();
        escolha.setSelectedFile(new File("backup_produtos.csv"));
        if (escolha.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            int total = service.fazerBackup(escolha.getSelectedFile());
            JOptionPane.showMessageDialog(this, total + " produto(s) salvos em\n" + escolha.getSelectedFile());
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    private Produto produtoSelecionado() {
        int linha = tabelaTodos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela.");
            return null;
        }
        return modeloTodos.getProduto(linha);
    }

    private void recarregar() {
        try {
            modeloTodos.setProdutos(service.listarTodos());
            modeloBaixo.setProdutos(service.listarEstoqueBaixo());
        } catch (SQLException ex) {
            mostrarErro(ex);
        }
    }

    private void mostrarErro(Exception ex) {
        int tipo = ex instanceof IllegalArgumentException ? JOptionPane.WARNING_MESSAGE : JOptionPane.ERROR_MESSAGE;
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", tipo);
    }
}
