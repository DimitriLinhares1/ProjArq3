package com.lojajogos.catalogo.repository;

import com.lojajogos.catalogo.model.Jogo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JogoRepository {

    private static JogoRepository instancia;

    private final Map<Integer, Jogo> jogosPorId = new LinkedHashMap<>();
    private int proximoId = 1;

    private JogoRepository() {
    }

    public static synchronized JogoRepository getInstancia() {
        if (instancia == null) {
            instancia = new JogoRepository();
        }
        return instancia;
    }

    public synchronized Jogo salvar(Jogo jogo) {
        jogo.setId(proximoId++);
        jogosPorId.put(jogo.getId(), jogo);
        return jogo;
    }

    public synchronized List<Jogo> listar() {
        return new ArrayList<>(jogosPorId.values());
    }

    public synchronized Jogo buscarPorId(int id) {
        return jogosPorId.get(id);
    }

    public synchronized Jogo atualizarPreco(int id, double novoPreco) {
        Jogo jogo = jogosPorId.get(id);
        if (jogo != null) {
            jogo.setPreco(novoPreco);
        }
        return jogo;
    }

    public synchronized boolean remover(int id) {
        return jogosPorId.remove(id) != null;
    }
}