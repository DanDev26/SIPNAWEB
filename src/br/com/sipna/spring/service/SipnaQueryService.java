package br.com.sipna.spring.service;

import br.com.sipna.database.ConnectionFactory;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;

@Service
public class SipnaQueryService {

    public List<Map<String, Object>> listarAlunos() {
        String sql = "SELECT id, username FROM usuarios WHERE perfil = 'ALUNO' ORDER BY username";
        List<Map<String, Object>> alunos = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("nome", rs.getString("username"));
                row.put("usuario", rs.getString("username"));
                alunos.add(row);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar alunos", e);
        }

        return alunos;
    }

    public List<Map<String, Object>> listarDisciplinas() {
        String sql = "SELECT id, nome FROM disciplinas ORDER BY nome";
        List<Map<String, Object>> disciplinas = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("nome", rs.getString("nome"));
                disciplinas.add(row);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar disciplinas", e);
        }

        return disciplinas;
    }

    public void registrarAula(int disciplinaId, int numeroAula, String dataAula, String professorUsername, String presentesCsv) {
        if (disciplinaId <= 0 || numeroAula <= 0 || dataAula == null || dataAula.isBlank() || professorUsername == null || professorUsername.isBlank()) {
            throw new IllegalArgumentException("Dados da aula inválidos");
        }

        int professorId = getUsuarioId(professorUsername);
        if (professorId <= 0) {
            throw new IllegalArgumentException("Professor não encontrado");
        }

        Set<Integer> presentes = parsePresentes(presentesCsv);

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
                        stmtFreq.setBoolean(3, presentes.contains(alunoId));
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
            throw new RuntimeException("Erro ao registrar aula", e);
        }
    }

    public List<Map<String, Object>> historicoAulas(String professorUsername) {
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

        List<Map<String, Object>> historico = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, professorUsername);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("materia", rs.getString("materia"));
                    row.put("data", rs.getString("data_aula"));
                    row.put("presentes", rs.getInt("presentes"));
                    row.put("total", rs.getInt("total_alunos"));
                    historico.add(row);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao consultar histórico", e);
        }

        return historico;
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
            throw new RuntimeException("Erro ao buscar usuário", e);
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

    private Set<Integer> parsePresentes(String presentesCsv) {
        Set<Integer> presentes = new HashSet<>();
        if (presentesCsv == null || presentesCsv.isBlank()) {
            return presentes;
        }
        for (String id : presentesCsv.split(",")) {
            if (!id.isBlank()) {
                presentes.add(Integer.parseInt(id.trim()));
            }
        }
        return presentes;
    }
}
