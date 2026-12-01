package dao;

import model.Cliente;
import model.Conta;
import model.ContaCorrente;
import model.ContaPoupanca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ContaDAO implements Dao<Conta> {

    @Override
    public void inserir(Conta conta) throws SQLException {
        String sql = "INSERT INTO conta (tipo, saldo, cliente_id) VALUES (?, ?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, conta.getTipo());
            ps.setDouble(2, conta.getSaldo());
            ps.setInt(3, conta.getCliente().getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void alterar(Conta conta) throws SQLException {
        String sql = "UPDATE conta SET tipo = ?, cliente_id = ? WHERE numero = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, conta.getTipo());
            ps.setInt(2, conta.getCliente().getId());
            ps.setInt(3, conta.getNumero());
            ps.executeUpdate();
        }
    }

    public void atualizarSaldo(Conta conta) throws SQLException {
        String sql = "UPDATE conta SET saldo = ? WHERE numero = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, conta.getSaldo());
            ps.setInt(2, conta.getNumero());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int numero) throws SQLException {
        String sql = "DELETE FROM conta WHERE numero = ?";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numero);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Conta> listar() throws SQLException {
        List<Conta> contas = new ArrayList<>();
        String sql = "SELECT c.numero, c.tipo, c.saldo, cl.id, cl.nome, cl.cpf "
                + "FROM conta c JOIN cliente cl ON cl.id = c.cliente_id ORDER BY c.numero";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getInt("id"), rs.getString("nome"), rs.getString("cpf"));
                contas.add(criarConta(rs.getString("tipo"), rs.getInt("numero"), cliente, rs.getDouble("saldo")));
            }
        }
        return contas;
    }

    public static Conta criarConta(String tipo, int numero, Cliente cliente, double saldo) {
        if (ContaPoupanca.TIPO.equals(tipo)) {
            return new ContaPoupanca(numero, cliente, saldo);
        }
        return new ContaCorrente(numero, cliente, saldo);
    }
}
