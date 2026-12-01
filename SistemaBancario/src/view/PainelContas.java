package view;

import dao.ClienteDAO;
import dao.ContaDAO;
import model.Cliente;
import model.Conta;
import model.ContaCorrente;
import model.ContaPoupanca;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PainelContas extends JPanel {

    private final ContaDAO contaDAO = new ContaDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private List<Conta> contas = new ArrayList<>();

    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{ContaCorrente.TIPO, ContaPoupanca.TIPO});

    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Número", "Cliente", "Tipo", "Saldo"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public PainelContas() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridLayout(2, 2, 5, 5));
        formulario.add(new JLabel("Cliente:"));
        formulario.add(cbCliente);
        formulario.add(new JLabel("Tipo:"));
        formulario.add(cbTipo);

        JButton btnInserir = new JButton("Abrir conta");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnInserir);
        botoes.add(btnAlterar);
        botoes.add(btnExcluir);

        JLabel lblLimite = new JLabel("Limite da conta corrente: " + Conta.formatarMoeda(ContaCorrente.LIMITE));

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.NORTH);
        topo.add(botoes, BorderLayout.CENTER);
        topo.add(lblLimite, BorderLayout.SOUTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        btnInserir.addActionListener(e -> inserir());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        tabela.getSelectionModel().addListSelectionListener(e -> preencherCampos());

        recarregar();
    }

    public void recarregar() {
        try {
            cbCliente.removeAllItems();
            for (Cliente c : clienteDAO.listar()) {
                cbCliente.addItem(c);
            }

            contas = contaDAO.listar();
            modelo.setRowCount(0);
            for (Conta c : contas) {
                modelo.addRow(new Object[]{c.getNumero(), c.getCliente().getNome(), c.getTipo(),
                        Conta.formatarMoeda(c.getSaldo())});
            }
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
    }

    private Conta contaSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma conta na tabela.");
            return null;
        }
        return contas.get(linha);
    }

    private void inserir() {
        Cliente cliente = (Cliente) cbCliente.getSelectedItem();
        if (cliente == null) {
            JOptionPane.showMessageDialog(this, "Cadastre um cliente primeiro.");
            return;
        }
        try {
            contaDAO.inserir(ContaDAO.criarConta((String) cbTipo.getSelectedItem(), 0, cliente, 0));
            recarregar();
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
    }

    private void alterar() {
        Conta conta = contaSelecionada();
        if (conta == null) {
            return;
        }
        String tipo = (String) cbTipo.getSelectedItem();
        if (ContaPoupanca.TIPO.equals(tipo) && conta.getSaldo() < 0) {
            JOptionPane.showMessageDialog(this, "Uma conta com saldo negativo não pode virar poupança.");
            return;
        }
        Cliente cliente = (Cliente) cbCliente.getSelectedItem();
        try {
            contaDAO.alterar(ContaDAO.criarConta(tipo, conta.getNumero(), cliente, conta.getSaldo()));
            recarregar();
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
    }

    private void excluir() {
        Conta conta = contaSelecionada();
        if (conta == null) {
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Excluir a conta " + conta.getNumero() + "?\nO extrato dela também será apagado.",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            contaDAO.excluir(conta.getNumero());
            recarregar();
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
    }

    private void preencherCampos() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        Conta conta = contas.get(linha);
        cbTipo.setSelectedItem(conta.getTipo());
        for (int i = 0; i < cbCliente.getItemCount(); i++) {
            if (cbCliente.getItemAt(i).getId() == conta.getCliente().getId()) {
                cbCliente.setSelectedIndex(i);
            }
        }
    }
}
