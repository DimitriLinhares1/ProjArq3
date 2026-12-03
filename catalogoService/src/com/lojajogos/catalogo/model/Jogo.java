package com.lojajogos.catalogo.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Jogo {

    private int id;
    private final String titulo;
    private final String genero;
    private final String plataforma;
    private double preco;
    private final int quantidadeEstoque;

    private Jogo(JogoBuilder b) {
        this.titulo = b.titulo;
        this.genero = b.genero;
        this.plataforma = b.plataforma;
        this.preco = b.preco;
        this.quantidadeEstoque = b.quantidadeEstoque;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public String getGenero() { return genero; }
    public String getPlataforma() { return plataforma; }
    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }
    public int getQuantidadeEstoque() { return quantidadeEstoque; }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("titulo", titulo);
        m.put("genero", genero);
        m.put("plataforma", plataforma);
        m.put("preco", preco);
        m.put("quantidadeEstoque", quantidadeEstoque);
        return m;
    }

    public static class JogoBuilder {
        private final String titulo;
        private String genero = "Não informado";
        private String plataforma = "Não informado";
        private double preco = 0.0;
        private int quantidadeEstoque = 1;

        public JogoBuilder(String titulo) {
            this.titulo = titulo;
        }

        public JogoBuilder genero(String genero) {
            this.genero = genero;
            return this;
        }

        public JogoBuilder plataforma(String plataforma) {
            this.plataforma = plataforma;
            return this;
        }

        public JogoBuilder preco(double preco) {
            this.preco = preco;
            return this;
        }

        public JogoBuilder quantidadeEstoque(int quantidadeEstoque) {
            this.quantidadeEstoque = quantidadeEstoque;
            return this;
        }

        public Jogo build() {
            return new Jogo(this);
        }
    }
}