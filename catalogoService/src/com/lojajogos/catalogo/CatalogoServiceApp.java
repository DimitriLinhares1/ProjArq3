package com.lojajogos.catalogo;

import com.lojajogos.catalogo.api.JogoApi;
import com.lojajogos.catalogo.repository.JogoRepository;
import com.lojajogos.catalogo.service.JogoService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class CatalogoServiceApp {

    public static void main(String[] args) throws IOException {
        int porta = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        JogoRepository repositorio = JogoRepository.getInstancia();
        JogoService servico = new JogoService(repositorio);
        JogoApi api = new JogoApi(servico);

        HttpServer servidor = HttpServer.create(new InetSocketAddress(porta), 0);
        servidor.createContext("/jogos", api);
        servidor.setExecutor(Executors.newFixedThreadPool(4));
        servidor.start();

        System.out.println("Serviço de catálogo rodando em http://localhost:" + porta + "/jogos");
    }
}

//cd C:\caminho\para\catalogoService
//(Get-ChildItem -Recurse src -Filter *.java).FullName | Out-File -Encoding ascii sources.txt
//javac --release 11 -encoding UTF-8 -d out "@sources.txt"
//java -cp out com.lojajogos.catalogo.CatalogoServiceApp