package dao;

import java.sql.SQLException;
import java.util.List;

public interface Dao<T> {

    void inserir(T objeto) throws SQLException;

    void alterar(T objeto) throws SQLException;

    void excluir(int id) throws SQLException;

    List<T> listar() throws SQLException;
}
