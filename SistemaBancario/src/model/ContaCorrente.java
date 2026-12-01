package model;

import exception.SaldoInsuficienteException;
import exception.ValorInvalidoException;

public class ContaCorrente extends Conta {

    public static final String TIPO = "Corrente";
    public static final double LIMITE = 500.0;

    public ContaCorrente(int numero, Cliente cliente, double saldo) {
        super(numero, cliente, saldo);
    }

    @Override
    public void sacar(double valor) throws ValorInvalidoException, SaldoInsuficienteException {
        validarValor(valor);
        if (saldo + LIMITE < valor) {
            throw new SaldoInsuficienteException("Saldo insuficiente. Disponível (com limite de "
                    + formatarMoeda(LIMITE) + "): " + formatarMoeda(saldo + LIMITE));
        }
        saldo -= valor;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}
