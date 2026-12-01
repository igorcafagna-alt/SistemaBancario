package view;

import dao.Conexao;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Component;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        super("Sistema Bancário");

        PainelClientes painelClientes = new PainelClientes();
        PainelContas painelContas = new PainelContas();
        PainelMovimentacao painelMovimentacao = new PainelMovimentacao();

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Clientes", painelClientes);
        abas.addTab("Contas", painelContas);
        abas.addTab("Movimentação", painelMovimentacao);

        abas.addChangeListener(e -> {
            Component aba = abas.getSelectedComponent();
            if (aba == painelClientes) {
                painelClientes.recarregar();
            } else if (aba == painelContas) {
                painelContas.recarregar();
            } else {
                painelMovimentacao.recarregar();
            }
        });

        add(abas);
        setSize(750, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    public static void mostrarErro(Component pai, SQLException e) {
        String mensagem;
        if ("23505".equals(e.getSQLState())) {
            mensagem = "Já existe um registro com esse CPF.";
        } else if ("23503".equals(e.getSQLState())) {
            mensagem = "Não é possível excluir: o cliente possui contas cadastradas.";
        } else {
            mensagem = "Erro no banco de dados: " + e.getMessage();
        }
        JOptionPane.showMessageDialog(pai, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void configurarVisual() {
        Locale.setDefault(Locale.of("pt", "BR"));
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        UIManager.put("OptionPane.yesButtonText", "Sim");
        UIManager.put("OptionPane.noButtonText", "Não");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.messageDialogTitle", "Mensagem");
    }

    public static void main(String[] args) {
        configurarVisual();

        try (Connection con = Conexao.getConnection()) {
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível conectar ao banco.\nVerifique se o Docker está rodando (docker compose up -d).",
                    "Erro de conexão", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
