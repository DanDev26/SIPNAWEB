package br.com.sipna.web;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class ApiServerMain {

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        ApiHandler handler = new ApiHandler();

        server.createContext("/api/auth/login", handler);
        server.createContext("/api/usuarios", handler);
        server.createContext("/api/boletim", handler);
        server.createContext("/api/alunos", handler);
        server.createContext("/api/disciplinas", handler);
        server.createContext("/api/aulas", handler);

        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("SIPNA API em http://localhost:8080");
    }
}
