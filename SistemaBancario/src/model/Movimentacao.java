package model;

import java.time.LocalDateTime;

public class Movimentacao {

    private final String tipo;
    private final double valor;
    private final LocalDateTime data;

    public Movimentacao(String tipo, double valor, LocalDateTime data) {
        this.tipo = tipo;
        this.valor = valor;
        this.data = data;
    }

    public String getTipo() { return tipo; }
    public double getValor() { return valor; }
    public LocalDateTime getData() { return data; }
}
