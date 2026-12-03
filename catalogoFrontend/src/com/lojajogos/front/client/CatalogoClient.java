package com.lojajogos.front.client;

import com.lojajogos.front.model.Jogo;
import com.lojajogos.front.util.Json;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CatalogoClient {

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private final String baseUrl;

    public CatalogoClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
    }

    public List<Jogo> listar() throws CatalogoException {
        HttpResponse<String> r = enviar(requisicao("/jogos").GET().build());
        verificar(r);
        List<Jogo> jogos = new ArrayList<>();
        try {
            for (Object item : Json.parseLista(r.body())) {
                jogos.add(Jogo.fromMap(asMapa(item)));
            }
        } catch (RuntimeException e) {
            throw new CatalogoException("Resposta inválida do serviço.");
        }
        return jogos;
    }

    public Jogo cadastrar(String titulo, String genero, String plataforma,
                          double preco, int quantidade) throws CatalogoException {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("titulo", titulo);
        corpo.put("genero", genero);
        corpo.put("plataforma", plataforma);
        corpo.put("preco", preco);
        corpo.put("quantidadeEstoque", quantidade);

        HttpRequest req = requisicao("/jogos")
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(Json.escrever(corpo), StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> r = enviar(req);
        verificar(r);
        return lerJogo(r);
    }

    public Jogo atualizarPreco(int id, double novoPreco) throws CatalogoException {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("preco", novoPreco);

        HttpRequest req = requisicao("/jogos/" + id + "/preco")
                .header("Content-Type", "application/json")
                .PUT(BodyPublishers.ofString(Json.escrever(corpo), StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> r = enviar(req);
        verificar(r);
        return lerJogo(r);
    }

    public void vender(int id) throws CatalogoException {
        HttpResponse<String> r = enviar(requisicao("/jogos/" + id).DELETE().build());
        verificar(r);
    }

    private HttpRequest.Builder requisicao(String caminho) {
        return HttpRequest.newBuilder(URI.create(baseUrl + caminho))
                .timeout(Duration.ofSeconds(5));
    }

    private HttpResponse<String> enviar(HttpRequest req) throws CatalogoException {
        try {
            return http.send(req, BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new CatalogoException("Não foi possível conectar ao serviço em " + baseUrl
                    + ".\nVerifique se o catalogo-service está rodando.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CatalogoException("Operação interrompida.");
        }
    }

    private void verificar(HttpResponse<String> r) throws CatalogoException {
        if (r.statusCode() < 400) {
            return;
        }
        String mensagem = "O serviço respondeu com erro " + r.statusCode() + ".";
        try {
            Object erro = Json.parseObjeto(r.body()).get("erro");
            if (erro != null) {
                mensagem = String.valueOf(erro);
            }
        } catch (RuntimeException ignorado) {
        }
        throw new CatalogoException(mensagem);
    }

    private Jogo lerJogo(HttpResponse<String> r) throws CatalogoException {
        try {
            return Jogo.fromMap(Json.parseObjeto(r.body()));
        } catch (RuntimeException e) {
            throw new CatalogoException("Resposta inválida do serviço.");
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMapa(Object o) {
        return (Map<String, Object>) o;
    }
}