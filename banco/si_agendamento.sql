-- =====================================================================
-- Sistema Integrado de Agendamento - banco de dados si_agendamento
-- Base: modelo do Projeto Integrador de banco de dados (servico, subservico,
-- cidadao e agendamento) + tabela usuario para o login com perfil.
-- ATENÇÃO: apaga e recria o banco si_agendamento.
-- =====================================================================

DROP DATABASE IF EXISTS si_agendamento;
CREATE DATABASE si_agendamento CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE si_agendamento;

-- ---------------------------------------------------------------------
-- TABELAS
-- ---------------------------------------------------------------------

CREATE TABLE servico (
  id_servico INT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(45) NOT NULL,
  descricao VARCHAR(255) NULL,
  PRIMARY KEY (id_servico)
);

CREATE TABLE subservico (
  id_subservico INT NOT NULL AUTO_INCREMENT,
  id_servico INT NOT NULL,
  nome VARCHAR(45) NOT NULL,
  tempo_estimado INT NULL,
  PRIMARY KEY (id_subservico),
  CONSTRAINT fk_id_servico
    FOREIGN KEY (id_servico) REFERENCES servico (id_servico)
);

CREATE TABLE cidadao (
  id_cidadao INT NOT NULL AUTO_INCREMENT,
  cpf VARCHAR(11) NOT NULL,
  nome_completo VARCHAR(255) NOT NULL,
  data_nascimento DATE NOT NULL,
  id_responsavel INT NULL,
  PRIMARY KEY (id_cidadao),
  UNIQUE INDEX cpf_UNIQUE (cpf ASC),
  CONSTRAINT fk_id_responsavel
    FOREIGN KEY (id_responsavel) REFERENCES cidadao (id_cidadao)
);

CREATE TABLE agendamento (
  id_agendamento INT NOT NULL AUTO_INCREMENT,
  id_cidadao INT NOT NULL,
  id_subservico INT NOT NULL,
  data_hora DATETIME NOT NULL,
  senha_gerada VARCHAR(45) NULL,
  status ENUM('pendente', 'confirmado', 'cancelado', 'concluido') NOT NULL,
  PRIMARY KEY (id_agendamento),
  INDEX idx_data_hora (data_hora),
  CONSTRAINT fk_id_cidadao
    FOREIGN KEY (id_cidadao) REFERENCES cidadao (id_cidadao),
  CONSTRAINT fk_id_subservico
    FOREIGN KEY (id_subservico) REFERENCES subservico (id_subservico)
);

-- usuários do sistema (RF007 / RNF003): a senha fica guardada como hash SHA-256
CREATE TABLE usuario (
  id_usuario INT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(100) NOT NULL,
  login VARCHAR(45) NOT NULL,
  senha_hash CHAR(64) NOT NULL,
  perfil ENUM('Atendente', 'Gerente') NOT NULL,
  PRIMARY KEY (id_usuario),
  UNIQUE INDEX login_UNIQUE (login ASC)
);

-- ---------------------------------------------------------------------
-- DADOS INICIAIS PARA TESTE
-- ---------------------------------------------------------------------

INSERT INTO servico (nome, descricao) VALUES
('Detran', 'Serviços relacionados a trânsito e veículos'),
('Identidade', 'Emissão de carteiras de identidade (RG)'),
('NAF', 'Núcleo de Assistência às Famílias'),
('Procon', 'Defesa do consumidor e direitos'),
('Assistência Social', 'Serviços de amparo social');

INSERT INTO subservico (id_servico, nome, tempo_estimado) VALUES
(1, 'Transferência de Veículos', 35),
(2, '1ª Via RG', 20),
(3, 'Emissão do CIPTEA', 40),
(4, 'Abertura de Reclamação', 45),
(3, 'Carteira de Visita Social', 25);

-- o id 4 (Enzo) é menor de idade e tem o id 1 (Carlos) como responsável
INSERT INTO cidadao (cpf, nome_completo, data_nascimento, id_responsavel) VALUES
('11111111111', 'Carlos Alberto Silva', '1985-05-20', NULL),
('22222222222', 'Mariana Souza', '1990-10-15', NULL),
('33333333333', 'Roberto Alves', '1978-02-10', NULL),
('44444444444', 'Enzo Silva', '2015-08-30', 1),
('55555555555', 'Fernanda Lima', '1995-12-05', NULL);

-- agendamentos na data de hoje, para a fila do dia abrir com movimento
INSERT INTO agendamento (id_cidadao, id_subservico, data_hora, senha_gerada, status) VALUES
(1, 1, TIMESTAMP(CURDATE(), '09:00:00'), 'DET-001', 'confirmado'),
(2, 2, TIMESTAMP(CURDATE(), '09:30:00'), 'IDE-001', 'pendente'),
(4, 3, TIMESTAMP(CURDATE(), '10:00:00'), 'NAF-001', 'confirmado'),
(3, 4, TIMESTAMP(CURDATE(), '10:30:00'), 'PRO-001', 'pendente'),
(5, 5, TIMESTAMP(CURDATE(), '11:00:00'), 'NAF-002', 'confirmado');

-- usuários de teste: maria / maria123 (Atendente) e joao / joao123 (Gerente)
INSERT INTO usuario (nome, login, senha_hash, perfil) VALUES
('Maria Oliveira', 'maria', SHA2('maria123', 256), 'Atendente'),
('João Pereira', 'joao', SHA2('joao123', 256), 'Gerente');

-- ---------------------------------------------------------------------
-- CONSULTAS DE CONFERÊNCIA
-- ---------------------------------------------------------------------

SELECT * FROM servico;
SELECT s.nome AS servico, sub.nome AS subservico, sub.tempo_estimado FROM subservico sub
  JOIN servico s ON s.id_servico = sub.id_servico ORDER BY s.nome;
SELECT c.nome_completo, r.nome_completo AS responsavel FROM cidadao c
  LEFT JOIN cidadao r ON r.id_cidadao = c.id_responsavel;
SELECT a.data_hora, a.senha_gerada, c.nome_completo, a.status FROM agendamento a
  JOIN cidadao c ON c.id_cidadao = a.id_cidadao ORDER BY a.data_hora;
SELECT login, perfil FROM usuario;
