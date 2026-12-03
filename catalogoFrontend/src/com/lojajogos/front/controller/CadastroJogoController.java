package com.lojajogos.front.controller;

import com.lojajogos.front.client.CatalogoClient;
import com.lojajogos.front.client.CatalogoException;
import com.lojajogos.front.model.Jogo;

import java.util.List;

public class CadastroJogoController {

    private final CatalogoClient cliente;

    // O cliente é recebido pelo construtor (baixo acoplamento).
    public CadastroJogoController(CatalogoClient cliente) {
        this.cliente = cliente;
    }

    public List<Jogo> listarJogos() throws CatalogoException {
        return cliente.listar();
    }

    public Jogo cadastrarJogo(String titulo, String genero, String plataforma,
                              double preco, int quantidade) throws CatalogoException {
        return cliente.cadastrar(titulo, genero, plataforma, preco, quantidade);
    }

    public Jogo atualizarPreco(int id, double novoPreco) throws CatalogoException {
        return cliente.atualizarPreco(id, novoPreco);
    }

    public void venderJogo(int id) throws CatalogoException {
        cliente.vender(id);
    }
}
