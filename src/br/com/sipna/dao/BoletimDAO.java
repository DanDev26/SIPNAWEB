package br.com.sipna.dao;

import br.com.sipna.model.Boletim;
import br.com.sipna.database.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class BoletimDAO {

    public Boletim getBoletimPorNome(String nomeAluno) {
        Boletim boletim = new Boletim(nomeAluno);

        String sql = """
                SELECT d.nome AS materia,
                       (SUM(CASE WHEN f.presente = 1 THEN 1 ELSE 0 END) * 100.0) / COUNT(*) AS frequencia
                FROM frequencia f
                INNER JOIN aulas a ON a.id = f.aula_id
                INNER JOIN disciplinas d ON d.id = a.disciplina_id
                INNER JOIN usuarios u ON u.id = f.aluno_id
                WHERE u.username = ?
                GROUP BY d.nome
                ORDER BY d.nome
                """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomeAluno);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    boletim.adicionarFrequencia(
                            rs.getString("materia"),
                            rs.getDouble("frequencia")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return boletim;
    }
}