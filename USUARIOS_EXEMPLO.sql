USE sipna_db;

INSERT INTO usuarios (username, password, perfil) VALUES
('admin_master', '123', 'ADMIN'),
('prof_matematica', '123', 'PROFESSOR'),
('prof_portugues', '123', 'PROFESSOR'),
('aluno_ana', '123', 'ALUNO'),
('aluno_bruno', '123', 'ALUNO'),
('aluno_clara', '123', 'ALUNO')
ON DUPLICATE KEY UPDATE
password = VALUES(password),
perfil = VALUES(perfil);
