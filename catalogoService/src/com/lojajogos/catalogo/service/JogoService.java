package com.lojajogos.catalogo.service;

import com.lojajogos.catalogo.model.Jogo;
import com.lojajogos.catalogo.repository.JogoRepository;

import java.util.List;

public class JogoService {

    private final JogoRepository repositorio;

    public JogoService(JogoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public Jogo cadastrar(String titulo, String genero, String plataforma,
                          double preco, int quantidade) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("O título é obrigatório.");
        }
        validarPreco(preco);
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }

        Jogo jogo = new Jogo.JogoBuilder(titulo.trim())
                .genero(valorOuPadrao(genero, "Não informado"))
                .plataforma(valorOuPadrao(plataforma, "Não informado"))
                .preco(preco)
                .quantidadeEstoque(quantidade)
                .build();

        return repositorio.salvar(jogo);
    }

    public List<Jogo> listar() {
        return repositorio.listar();
    }

    public Jogo buscar(int id) {
        return repositorio.buscarPorId(id);
    }

    public Jogo atualizarPreco(int id, double novoPreco) {
        validarPreco(novoPreco);
        return repositorio.atualizarPreco(id, novoPreco);
    }

    /** Venda: o jogo vendido é removido do estoque. */
    public boolean vender(int id) {
        return repositorio.remover(id);
    }

    private void validarPreco(double preco) {
        if (Double.isNaN(preco) || Double.isInfinite(preco) || preco < 0) {
            throw new IllegalArgumentException("O preço deve ser um número maior ou igual a zero.");
        }
    }

    private String valorOuPadrao(String valor, String padrao) {
        return (valor == null || valor.trim().isEmpty()) ? padrao : valor.trim();
    }
}