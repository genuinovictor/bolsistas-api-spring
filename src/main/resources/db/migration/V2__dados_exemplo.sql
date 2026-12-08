-- Dados fictícios para demonstração (CPFs válidos gerados aleatoriamente, não pertencem a ninguém).
INSERT INTO bolsista (nome, cpf, email, programa, lotacao, valor_mensal, data_inicio, data_fim, status, criado_em) VALUES
('Ana Beatriz Lima',      '52998224725', 'ana.lima@exemplo.org',      'Extensão Rural',     'João Pessoa',    2500.00, '2026-01-01', '2026-12-31', 'ATIVO',     CURRENT_TIMESTAMP),
('Carlos Eduardo Silva',  '11144477735', 'carlos.silva@exemplo.org',  'Extensão Rural',     'Campina Grande', 2500.00, '2026-03-10', '2027-03-09', 'ATIVO',     CURRENT_TIMESTAMP),
('Fernanda Costa',        '39053344705', 'fernanda.costa@exemplo.org','Pesquisa Aplicada',  'Patos',          3200.00, '2025-08-01', '2026-11-20', 'ATIVO',     CURRENT_TIMESTAMP),
('João Pedro Araújo',     '15350946056', 'joao.araujo@exemplo.org',   'Pesquisa Aplicada',  'Sousa',          3200.00, '2026-02-01', '2027-01-31', 'SUSPENSO',  CURRENT_TIMESTAMP),
('Mariana Rocha',         '71428793860', 'mariana.rocha@exemplo.org', 'Tecnologia',         'João Pessoa',    4000.00, '2026-06-15', '2027-06-14', 'ATIVO',     CURRENT_TIMESTAMP),
('Rafael Nunes',          '87748248800', 'rafael.nunes@exemplo.org',  'Tecnologia',         'Campina Grande', 4000.00, '2025-01-01', '2025-12-31', 'DESLIGADO', CURRENT_TIMESTAMP);
