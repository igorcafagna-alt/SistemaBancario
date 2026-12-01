package view;

import dao.ContaDAO;
import dao.MovimentacaoDAO;
import exception.SaldoInsuficienteException;
import exception.ValorInvalidoException;
import model.Conta;
import model.Movimentacao;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;

public class PainelMovimentacao extends JPanel {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String DEPOSITO = "Depósito";
    private static final String SAQUE = "Saque";

    private final ContaDAO contaDAO = new ContaDAO();
    private final MovimentacaoDAO movimentacaoDAO = new MovimentacaoDAO();

    private final JComboBox<Conta> cbConta = new JComboBox<>();
    private final JTextField txtValor = new JTextField();
    private final JLabel lblSaldo = new JLabel("Saldo: -");

    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Data", "Tipo", "Valor"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };

    public PainelMovimentacao() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridLayout(2, 2, 5, 5));
        formulario.add(new JLabel("Conta:"));
        formulario.add(cbConta);
        formulario.add(new JLabel("Valor (R$):"));
        formulario.add(txtValor);

        JButton btnDepositar = new JButton("Depositar");
        JButton btnSacar = new JButton("Sacar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnDepositar);
        botoes.add(btnSacar);
        botoes.add(lblSaldo);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.NORTH);
        topo.add(botoes, BorderLayout.SOUTH);

        JPanel extrato = new JPanel(new BorderLayout());
        extrato.setBorder(BorderFactory.createTitledBorder("Extrato"));
        extrato.add(new JScrollPane(new JTable(modelo)));

        add(topo, BorderLayout.NORTH);
        add(extrato, BorderLayout.CENTER);

        btnDepositar.addActionListener(e -> movimentar(DEPOSITO));
        btnSacar.addActionListener(e -> movimentar(SAQUE));
        cbConta.addActionListener(e -> atualizarExtrato());

        recarregar();
    }

    public void recarregar() {
        Conta selecionada = (Conta) cbConta.getSelectedItem();
        try {
            cbConta.removeAllItems();
            for (Conta c : contaDAO.listar()) {
                cbConta.addItem(c);
                if (selecionada != null && c.getNumero() == selecionada.getNumero()) {
                    cbConta.setSelectedItem(c);
                }
            }
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
        atualizarExtrato();
    }

    private void atualizarExtrato() {
        modelo.setRowCount(0);
        Conta conta = (Conta) cbConta.getSelectedItem();
        if (conta == null) {
            lblSaldo.setText("Saldo: -");
            return;
        }
        lblSaldo.setText("Saldo: " + Conta.formatarMoeda(conta.getSaldo()));
        try {
            for (Movimentacao m : movimentacaoDAO.extrato(conta.getNumero())) {
                modelo.addRow(new Object[]{m.getData().format(FORMATO_DATA), m.getTipo(),
                        Conta.formatarMoeda(m.getValor())});
            }
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
    }

    private void movimentar(String tipo) {
        Conta conta = (Conta) cbConta.getSelectedItem();
        if (conta == null) {
            JOptionPane.showMessageDialog(this, "Abra uma conta primeiro.");
            return;
        }
        try {
            double valor = Double.parseDouble(txtValor.getText().trim().replace(",", "."));
            if (DEPOSITO.equals(tipo)) {
                conta.depositar(valor);
            } else {
                conta.sacar(valor);
            }
            contaDAO.atualizarSaldo(conta);
            movimentacaoDAO.inserir(conta.getNumero(), tipo, valor);
            txtValor.setText("");
            JOptionPane.showMessageDialog(this, tipo + " realizado com sucesso.");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Digite um valor numérico. Ex.: 150,00",
                    "Valor inválido", JOptionPane.WARNING_MESSAGE);
        } catch (ValorInvalidoException | SaldoInsuficienteException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Operação não realizada", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
        recarregar();
    }
}
