package com.lojajogos.front.model;

import java.util.Map;

public class Jogo {

    private final int id;
    private final String titulo;
    private final String genero;
    private final String plataforma;
    private final double preco;
    private final int quantidadeEstoque;

    public Jogo(int id, String titulo, String genero, String plataforma,
                double preco, int quantidadeEstoque) {
        this.id = id;
        this.titulo = titulo;
        this.genero = genero;
        this.plataforma = plataforma;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
    }

    /** Monta o Jogo a partir do objeto JSON já convertido em Map. */
    public static Jogo fromMap(Map<String, Object> m) {
        return new Jogo(
                ((Number) m.get("id")).intValue(),
                String.valueOf(m.get("titulo")),
                String.valueOf(m.get("genero")),
                String.valueOf(m.get("plataforma")),
                ((Number) m.get("preco")).doubleValue(),
                ((Number) m.get("quantidadeEstoque")).intValue());
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getGenero() { return genero; }
    public String getPlataforma() { return plataforma; }
    public double getPreco() { return preco; }
    public int getQuantidadeEstoque() { return quantidadeEstoque; }
}