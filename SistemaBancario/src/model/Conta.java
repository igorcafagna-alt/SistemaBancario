package model;

import exception.SaldoInsuficienteException;
import exception.ValorInvalidoException;

public abstract class Conta {

    private final int numero;
    private Cliente cliente;
    protected double saldo;

    public Conta(int numero, Cliente cliente, double saldo) {
        this.numero = numero;
        this.cliente = cliente;
        this.saldo = saldo;
    }

    public void depositar(double valor) throws ValorInvalidoException {
        validarValor(valor);
        saldo += valor;
    }

    public abstract void sacar(double valor) throws ValorInvalidoException, SaldoInsuficienteException;

    public abstract String getTipo();

    protected static void validarValor(double valor) throws ValorInvalidoException {
        if (valor <= 0) {
            throw new ValorInvalidoException("O valor deve ser maior que zero.");
        }
    }

    public static String formatarMoeda(double valor) {
        return String.format("R$ %,.2f", valor);
    }

    public int getNumero() { return numero; }
    public Cliente getCliente() { return cliente; }
    public double getSaldo() { return saldo; }

    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    @Override
    public String toString() {
        return "Conta " + numero + " - " + cliente.getNome() + " (" + getTipo() + ")";
    }
}
