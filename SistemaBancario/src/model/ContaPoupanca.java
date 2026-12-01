package model;

import exception.SaldoInsuficienteException;
import exception.ValorInvalidoException;

public class ContaPoupanca extends Conta {

    public static final String TIPO = "Poupança";

    public ContaPoupanca(int numero, Cliente cliente, double saldo) {
        super(numero, cliente, saldo);
    }

    @Override
    public void sacar(double valor) throws ValorInvalidoException, SaldoInsuficienteException {
        validarValor(valor);
        if (saldo < valor) {
            throw new SaldoInsuficienteException("Saldo insuficiente. Disponível: " + formatarMoeda(saldo));
        }
        saldo -= valor;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}
