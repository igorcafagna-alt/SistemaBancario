package view;

import dao.ClienteDAO;
import model.Cliente;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PainelClientes extends JPanel {

    private final ClienteDAO dao = new ClienteDAO();
    private List<Cliente> clientes = new ArrayList<>();

    private final JTextField txtNome = new JTextField();
    private final JTextField txtCpf = new JTextField();
    private final JTextField txtBusca = new JTextField(20);

    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"ID", "Nome", "CPF"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public PainelClientes() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new GridLayout(2, 2, 5, 5));
        formulario.add(new JLabel("Nome:"));
        formulario.add(txtNome);
        formulario.add(new JLabel("CPF:"));
        formulario.add(txtCpf);

        JButton btnInserir = new JButton("Inserir");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnInserir);
        botoes.add(btnAlterar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);

        JButton btnBuscar = new JButton("Buscar");
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.add(new JLabel("Buscar por nome:"));
        busca.add(txtBusca);
        busca.add(btnBuscar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.NORTH);
        topo.add(botoes, BorderLayout.CENTER);
        topo.add(busca, BorderLayout.SOUTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        btnInserir.addActionListener(e -> inserir());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());
        btnBuscar.addActionListener(e -> recarregar());
        tabela.getSelectionModel().addListSelectionListener(e -> preencherCampos());

        recarregar();
    }

    public void recarregar() {
        try {
            clientes = dao.buscarPorNome(txtBusca.getText().trim());
            modelo.setRowCount(0);
            for (Cliente c : clientes) {
                modelo.addRow(new Object[]{c.getId(), c.getNome(), c.getCpf()});
            }
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
    }

    private boolean camposValidos() {
        if (txtNome.getText().isBlank() || txtCpf.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Preencha o nome e o CPF.");
            return false;
        }
        return true;
    }

    private Cliente clienteSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela.");
            return null;
        }
        return clientes.get(linha);
    }

    private void inserir() {
        if (!camposValidos()) {
            return;
        }
        try {
            dao.inserir(new Cliente(0, txtNome.getText().trim(), txtCpf.getText().trim()));
            limpar();
            recarregar();
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
    }

    private void alterar() {
        Cliente cliente = clienteSelecionado();
        if (cliente == null || !camposValidos()) {
            return;
        }
        cliente.setNome(txtNome.getText().trim());
        cliente.setCpf(txtCpf.getText().trim());
        try {
            dao.alterar(cliente);
            limpar();
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
        recarregar();
    }

    private void excluir() {
        Cliente cliente = clienteSelecionado();
        if (cliente == null) {
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this, "Excluir o cliente " + cliente.getNome() + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.excluir(cliente.getId());
            limpar();
            recarregar();
        } catch (SQLException e) {
            TelaPrincipal.mostrarErro(this, e);
        }
    }

    private void preencherCampos() {
        int linha = tabela.getSelectedRow();
        if (linha >= 0) {
            txtNome.setText(clientes.get(linha).getNome());
            txtCpf.setText(clientes.get(linha).getCpf());
        }
    }

    private void limpar() {
        txtNome.setText("");
        txtCpf.setText("");
        tabela.clearSelection();
    }
}
