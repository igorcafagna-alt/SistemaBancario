package dao;

import model.Movimentacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoDAO {

    public void inserir(int numeroConta, String tipo, double valor) throws SQLException {
        String sql = "INSERT INTO movimentacao (conta_numero, tipo, valor) VALUES (?, ?, ?)";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numeroConta);
            ps.setString(2, tipo);
            ps.setDouble(3, valor);
            ps.executeUpdate();
        }
    }

    public List<Movimentacao> extrato(int numeroConta) throws SQLException {
        List<Movimentacao> lista = new ArrayList<>();
        String sql = "SELECT tipo, valor, data FROM movimentacao WHERE conta_numero = ? ORDER BY data DESC";
        try (Connection con = Conexao.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numeroConta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Movimentacao(rs.getString("tipo"), rs.getDouble("valor"),
                            rs.getTimestamp("data").toLocalDateTime()));
                }
            }
        }
        return lista;
    }
}
