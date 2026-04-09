package br.com.sipna.web;

import br.com.sipna.model.Boletim;
import br.com.sipna.model.Usuario;
import br.com.sipna.database.ConnectionFactory;
import br.com.sipna.service.BoletimService;
import br.com.sipna.service.UsuarioService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.StringJoiner;
import java.util.Set;

public class ApiHandler implements HttpHandler {

    private final UsuarioService usuarioService = new UsuarioService();
    private final BoletimService boletimService = new BoletimService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("/api/auth/login".equals(path) && "POST".equalsIgnoreCase(method)) {
                login(exchange);
                return;
            }
            if ("/api/usuarios".equals(path) && "GET".equalsIgnoreCase(method)) {
                listarUsuarios(exchange);
                return;
            }
            if ("/api/usuarios".equals(path) && "POST".equalsIgnoreCase(method)) {
                criarUsuario(exchange);
                return;
            }
            if (path.startsWith("/api/usuarios/") && "DELETE".equalsIgnoreCase(method)) {
                removerUsuario(exchange);
                return;
            }
            if ("/api/boletim".equals(path) && "GET".equalsIgnoreCase(method)) {
                boletimPorAluno(exchange);
                return;
            }
            if ("/api/alunos".equals(path) && "GET".equalsIgnoreCase(method)) {
                listarAlunos(exchange);
                return;
            }
            if ("/api/disciplinas".equals(path) && "GET".equalsIgnoreCase(method)) {
                listarDisciplinas(exchange);
                return;
            }
            if ("/api/aulas".equals(path) && "POST".equalsIgnoreCase(method)) {
                registrarAula(exchange);
                return;
            }
            if ("/api/aulas".equals(path) && "GET".equalsIgnoreCase(method)) {
                historicoAulas(exchange);
                return;
            }

            writeJson(exchange, 404, "{\"erro\":\"Endpoint não encontrado\"}");
        } catch (IllegalArgumentException e) {
            writeJson(exchange, 400, "{\"erro\":\"" + JsonUtil.escape(e.getMessage()) + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            writeJson(exchange, 500, "{\"erro\":\"Erro interno\"}");
        }
    }

    private void login(HttpExchange exchange) throws IOException {
        Map<String, String> body = JsonUtil.parseSimpleObject(readBody(exchange));
        String username = body.getOrDefault("username", "").trim();
        String password = body.getOrDefault("password", "").trim();

        Usuario user = usuarioService.login(username, password);
        if (user == null) {
            writeJson(exchange, 401, "{\"erro\":\"Usuário ou senha inválidos\"}");
            return;
        }

        writeJson(exchange, 200, userToJson(user));
    }

    private void listarUsuarios(HttpExchange exchange) throws IOException {
        List<Usuario> usuarios = usuarioService.listarUsuarios();
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        for (Usuario usuario : usuarios) {
            joiner.add(userToJson(usuario));
        }
        writeJson(exchange, 200, joiner.toString());
    }

    private void criarUsuario(HttpExchange exchange) throws IOException {
        Map<String, String> body = JsonUtil.parseSimpleObject(readBody(exchange));
        String username = body.getOrDefault("username", "").trim();
        String password = body.getOrDefault("password", "").trim();
        String perfil = body.getOrDefault("perfil", "").trim().toUpperCase();

        if (usuarioService.usuarioJaExiste(username)) {
            writeJson(exchange, 409, "{\"erro\":\"Usuário já cadastrado\"}");
            return;
        }

        usuarioService.cadastrarUsuario(
                username,
                password,
                br.com.sipna.model.Perfil.valueOf(perfil)
        );

        Usuario created = usuarioService.login(username, password);
        writeJson(exchange, 201, userToJson(created));
    }

    private void removerUsuario(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String username = path.substring("/api/usuarios/".length()).trim();
        username = URLDecoder.decode(username, StandardCharsets.UTF_8);

        if (username.isBlank()) {
            throw new IllegalArgumentException("Usuário inválido");
        }

        boolean removed = usuarioService.removerUsuario(username);
        if (!removed) {
            writeJson(exchange, 404, "{\"erro\":\"Usuário não encontrado\"}");
            return;
        }

        writeJson(exchange, 200, "{\"ok\":true}");
    }

    private void boletimPorAluno(HttpExchange exchange) throws IOException {
        String aluno = getQueryParam(exchange.getRequestURI().getRawQuery(), "aluno");
        if (aluno == null || aluno.isBlank()) {
            throw new IllegalArgumentException("Parâmetro 'aluno' é obrigatório");
        }

        Boletim boletim = boletimService.gerarBoletim(aluno);
        StringJoiner materiasJson = new StringJoiner(",", "[", "]");

        for (Map.Entry<String, Double> item : boletim.getFrequenciaPorMateria().entrySet()) {
            materiasJson.add(
                    "{\"materia\":\"" + JsonUtil.escape(item.getKey()) + "\"," +
                    "\"frequencia\":" + String.format(java.util.Locale.US, "%.2f", item.getValue()) + "}"
            );
        }

        String json = "{"
                + "\"aluno\":\"" + JsonUtil.escape(boletim.getAluno()) + "\","
                + "\"materias\":" + materiasJson
                + "}";

        writeJson(exchange, 200, json);
    }

    private void listarAlunos(HttpExchange exchange) throws IOException {
        String sql = "SELECT id, username FROM usuarios WHERE perfil = 'ALUNO' ORDER BY username";
        StringJoiner joiner = new StringJoiner(",", "[", "]");

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                joiner.add("{"
                        + "\"id\":" + rs.getInt("id") + ","
                        + "\"nome\":\"" + JsonUtil.escape(rs.getString("username")) + "\","
                        + "\"usuario\":\"" + JsonUtil.escape(rs.getString("username")) + "\""
                        + "}");
            }
        } catch (Exception e) {
            throw new IOException(e);
        }

        writeJson(exchange, 200, joiner.toString());
    }

    private void listarDisciplinas(HttpExchange exchange) throws IOException {
        String sql = "SELECT id, nome FROM disciplinas ORDER BY nome";
        StringJoiner joiner = new StringJoiner(",", "[", "]");

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                joiner.add("{"
                        + "\"id\":" + rs.getInt("id") + ","
                        + "\"nome\":\"" + JsonUtil.escape(rs.getString("nome")) + "\""
                        + "}");
            }
        } catch (Exception e) {
            throw new IOException(e);
        }

        writeJson(exchange, 200, joiner.toString());
    }

    private void registrarAula(HttpExchange exchange) throws IOException {
        Map<String, String> body = JsonUtil.parseSimpleObject(readBody(exchange));
        int disciplinaId = Integer.parseInt(body.getOrDefault("disciplinaId", "0"));
        int numeroAula = Integer.parseInt(body.getOrDefault("numeroAula", "0"));
        String dataAula = body.getOrDefault("dataAula", "").trim();
        String professor = body.getOrDefault("professor", "").trim();
        String presentesRaw = body.getOrDefault("presentes", "").trim();

        if (disciplinaId <= 0 || numeroAula <= 0 || dataAula.isBlank() || professor.isBlank()) {
            throw new IllegalArgumentException("Dados da aula inválidos");
        }

        int professorId = getUsuarioId(professor);
        if (professorId <= 0) {
            throw new IllegalArgumentException("Professor não encontrado");
        }

        Set<Integer> presentesSet = new HashSet<>();
        if (!presentesRaw.isBlank()) {
            String[] ids = presentesRaw.split(",");
            for (String id : ids) {
                if (!id.isBlank()) {
                    presentesSet.add(Integer.parseInt(id.trim()));
                }
            }
        }

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int aulaId;
                String insertAula = "INSERT INTO aulas (disciplina_id, data_aula, professor_id) VALUES (?,?,?)";
                try (PreparedStatement stmt = conn.prepareStatement(insertAula, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    stmt.setInt(1, disciplinaId);
                    stmt.setDate(2, java.sql.Date.valueOf(dataAula));
                    stmt.setInt(3, professorId);
                    stmt.executeUpdate();
                    try (ResultSet keys = stmt.getGeneratedKeys()) {
                        keys.next();
                        aulaId = keys.getInt(1);
                    }
                }

                List<Integer> alunos = listarIdsAlunos(conn);
                String insertFreq = "INSERT INTO frequencia (aluno_id, aula_id, presente) VALUES (?,?,?)";
                try (PreparedStatement stmtFreq = conn.prepareStatement(insertFreq)) {
                    for (Integer alunoId : alunos) {
                        stmtFreq.setInt(1, alunoId);
                        stmtFreq.setInt(2, aulaId);
                        stmtFreq.setBoolean(3, presentesSet.contains(alunoId));
                        stmtFreq.addBatch();
                    }
                    stmtFreq.executeBatch();
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            throw new IOException(e);
        }

        writeJson(exchange, 201, "{\"ok\":true,\"numeroAula\":" + numeroAula + "}");
    }

    private void historicoAulas(HttpExchange exchange) throws IOException {
        String professor = getQueryParam(exchange.getRequestURI().getRawQuery(), "professor");
        if (professor == null || professor.isBlank()) {
            throw new IllegalArgumentException("Parâmetro 'professor' é obrigatório");
        }

        String sql = """
                SELECT a.id, d.nome AS materia, a.data_aula,
                       COUNT(f.id) AS total_alunos,
                       SUM(CASE WHEN f.presente = 1 THEN 1 ELSE 0 END) AS presentes
                FROM aulas a
                INNER JOIN disciplinas d ON d.id = a.disciplina_id
                INNER JOIN usuarios p ON p.id = a.professor_id
                LEFT JOIN frequencia f ON f.aula_id = a.id
                WHERE p.username = ?
                GROUP BY a.id, d.nome, a.data_aula
                ORDER BY a.data_aula DESC, a.id DESC
                LIMIT 20
                """;

        StringJoiner joiner = new StringJoiner(",", "[", "]");
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, professor);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    joiner.add("{"
                            + "\"id\":" + rs.getInt("id") + ","
                            + "\"materia\":\"" + JsonUtil.escape(rs.getString("materia")) + "\","
                            + "\"data\":\"" + rs.getString("data_aula") + "\","
                            + "\"presentes\":" + rs.getInt("presentes") + ","
                            + "\"total\":" + rs.getInt("total_alunos")
                            + "}");
                }
            }
        } catch (Exception e) {
            throw new IOException(e);
        }

        writeJson(exchange, 200, joiner.toString());
    }

    private int getUsuarioId(String username) {
        String sql = "SELECT id FROM usuarios WHERE username = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    private List<Integer> listarIdsAlunos(Connection conn) throws Exception {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT id FROM usuarios WHERE perfil = 'ALUNO'";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        }
        return ids;
    }

    private static String getQueryParam(String rawQuery, String key) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return null;
        }
        String[] pairs = rawQuery.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && key.equals(kv[0])) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static String userToJson(Usuario user) {
        if (user == null) {
            return "null";
        }
        String perfilFront = user.getPerfil().name().toLowerCase();
        return "{"
                + "\"nome\":\"" + JsonUtil.escape(user.getUsername()) + "\","
                + "\"usuario\":\"" + JsonUtil.escape(user.getUsername()) + "\","
                + "\"perfil\":\"" + JsonUtil.escape(perfilFront) + "\""
                + "}";
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void writeJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,DELETE,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }
}
