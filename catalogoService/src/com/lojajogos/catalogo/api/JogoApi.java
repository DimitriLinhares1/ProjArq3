package com.lojajogos.catalogo.api;

import com.lojajogos.catalogo.model.Jogo;
import com.lojajogos.catalogo.service.JogoService;
import com.lojajogos.catalogo.util.Json;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class JogoApi implements HttpHandler {

    private final JogoService servico;

    public JogoApi(JogoService servico) {
        this.servico = servico;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String metodo = ex.getRequestMethod();
        String caminho = ex.getRequestURI().getPath();
        int status;
        try {
            status = rotear(ex, metodo, caminho);
        } catch (IllegalArgumentException e) {
            // dados inválidos (JSON quebrado, título vazio, preço negativo, id não numérico...)
            status = 400;
            responder(ex, status, Collections.singletonMap("erro", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            status = 500;
            responder(ex, status, Collections.singletonMap("erro", "Erro interno do servidor."));
        }
        System.out.println(metodo + " " + caminho + " -> " + status);
    }

    private int rotear(HttpExchange ex, String metodo, String caminho) throws IOException {
        String[] p = caminho.split("/");

        if (p.length == 2) {
            if (metodo.equals("GET")) {
                return listar(ex);
            }
            if (metodo.equals("POST")) {
                return cadastrar(ex);
            }
            return responder(ex, 405, erro("Método não permitido."));
        }

        if (p.length == 3) {
            int id = lerId(p[2]);
            if (metodo.equals("GET")) {
                Jogo jogo = servico.buscar(id);
                return jogo == null ? naoEncontrado(ex) : responder(ex, 200, jogo.toMap());
            }
            if (metodo.equals("DELETE")) {
                return servico.vender(id) ? responder(ex, 204, null) : naoEncontrado(ex);
            }
            return responder(ex, 405, erro("Método não permitido."));
        }

        if (p.length == 4 && p[3].equals("preco")) {
            if (!metodo.equals("PUT")) {
                return responder(ex, 405, erro("Método não permitido."));
            }
            int id = lerId(p[2]);
            Map<String, Object> corpo = lerCorpo(ex);
            Jogo jogo = servico.atualizarPreco(id, numero(corpo, "preco"));
            return jogo == null ? naoEncontrado(ex) : responder(ex, 200, jogo.toMap());
        }

        return responder(ex, 404, erro("Rota não encontrada."));
    }

    private int listar(HttpExchange ex) throws IOException {
        List<Object> lista = new ArrayList<>();
        for (Jogo j : servico.listar()) {
            lista.add(j.toMap());
        }
        return responder(ex, 200, lista);
    }

    private int cadastrar(HttpExchange ex) throws IOException {
        Map<String, Object> c = lerCorpo(ex);
        Jogo jogo = servico.cadastrar(
                texto(c, "titulo"),
                texto(c, "genero"),
                texto(c, "plataforma"),
                numero(c, "preco"),
                inteiro(c, "quantidadeEstoque"));
        return responder(ex, 201, jogo.toMap());
    }



    private int lerId(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O id deve ser um número inteiro.");
        }
    }

    private Map<String, Object> lerCorpo(HttpExchange ex) throws IOException {
        String texto = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return Json.parseObjeto(texto);
    }

    private String texto(Map<String, Object> c, String chave) {
        Object v = c.get(chave);
        if (v == null) return null;
        if (!(v instanceof String)) {
            throw new IllegalArgumentException("O campo '" + chave + "' deve ser um texto.");
        }
        return (String) v;
    }

    private double numero(Map<String, Object> c, String chave) {
        Object v = c.get(chave);
        if (!(v instanceof Number)) {
            throw new IllegalArgumentException("O campo '" + chave + "' é obrigatório e deve ser numérico.");
        }
        return ((Number) v).doubleValue();
    }

    private int inteiro(Map<String, Object> c, String chave) {
        if (!c.containsKey(chave)) {
            return 1; // mesmo padrão do Builder
        }
        double n = numero(c, chave);
        if (n != Math.floor(n) || n > Integer.MAX_VALUE || n < Integer.MIN_VALUE) {
            throw new IllegalArgumentException("O campo '" + chave + "' deve ser um número inteiro.");
        }
        return (int) n;
    }

    private Map<String, Object> erro(String mensagem) {
        return Collections.singletonMap("erro", mensagem);
    }

    private int naoEncontrado(HttpExchange ex) throws IOException {
        return responder(ex, 404, erro("Jogo não encontrado."));
    }

    private int responder(HttpExchange ex, int status, Object corpo) throws IOException {
        if (corpo == null) {
            ex.sendResponseHeaders(status, -1);
            ex.close();
            return status;
        }
        byte[] bytes = Json.escrever(corpo).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
        return status;
    }
}