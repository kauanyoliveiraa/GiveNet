-- =============================================
-- Schema - Give Net
-- SQL Server Management Studio
-- =============================================

CREATE DATABASE givenet;
GO

USE givenet;
GO

-- =============================================
-- Tabela: usuario
-- =============================================
CREATE TABLE usuario (
    id       BIGINT IDENTITY(1,1) PRIMARY KEY,
    nome     VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE,
    senha    VARCHAR(255) NOT NULL,
    telefone VARCHAR(20),
    role     VARCHAR(20)  NOT NULL DEFAULT 'USER'
);
GO

-- =============================================
-- Tabela: ong
-- =============================================
CREATE TABLE ong (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    nome           VARCHAR(100) NOT NULL,
    email          VARCHAR(150),
    telefone       VARCHAR(20),
    endereco       VARCHAR(255),
    tipos_aceitos  VARCHAR(255),   -- ex: "roupa,alimento,eletronico"
    horarios       VARCHAR(255),   -- ex: "08:00-12:00,14:00-18:00"
    aceita_coleta  BIT NOT NULL DEFAULT 0,
    restricoes     VARCHAR(500)
);
GO

-- =============================================
-- Tabela: doacao
-- =============================================
CREATE TABLE doacao (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    nome        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL,
    horario     VARCHAR(10)  NOT NULL,
    data        VARCHAR(50),
    usuario_id  BIGINT       NOT NULL,
    ong_id      BIGINT       NOT NULL,
    itens_tipo  VARCHAR(255),   -- ex: "roupa,alimento"
    status      VARCHAR(20)  NOT NULL DEFAULT 'AGENDADO', -- AGENDADO | ENTREGUE | CANCELADO
    CONSTRAINT fk_doacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    CONSTRAINT fk_doacao_ong     FOREIGN KEY (ong_id)     REFERENCES ong(id)
);
GO

-- =============================================
-- Tabela: chat
-- =============================================
CREATE TABLE chat (
    id       BIGINT IDENTITY(1,1) PRIMARY KEY,
    usuario  VARCHAR(100),
    mensagem VARCHAR(500) NOT NULL,
    data     VARCHAR(50)
);
GO

-- =============================================
-- Tabela: audit_log
-- =============================================
CREATE TABLE audit_log (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    usuario_id  BIGINT       NOT NULL,
    acao        VARCHAR(100) NOT NULL,   -- ex: CRIAR_DOACAO, CANCELAR_DOACAO, CONFIRMAR_ENTREGA
    detalhe     VARCHAR(255),
    data_hora   DATETIME2    NOT NULL DEFAULT GETDATE()
);
GO

-- =============================================
-- Tabela: doacao_status_history
-- =============================================
CREATE TABLE doacao_status_history (
    id                       BIGINT IDENTITY(1,1) PRIMARY KEY,
    doacao_id                BIGINT      NOT NULL,
    status_anterior          VARCHAR(20) NOT NULL,
    status_novo              VARCHAR(20) NOT NULL,
    alterado_por_usuario_id  BIGINT      NOT NULL,
    data_hora                DATETIME2   NOT NULL DEFAULT GETDATE(),
    CONSTRAINT fk_history_doacao   FOREIGN KEY (doacao_id)               REFERENCES doacao(id),
    CONSTRAINT fk_history_usuario  FOREIGN KEY (alterado_por_usuario_id) REFERENCES usuario(id)
);
GO

-- =============================================
-- Dados iniciais - Usuarios
-- =============================================
INSERT INTO usuario (nome, email, senha, telefone, role) VALUES
('Luiz',          'luiz95215@adm.givenet',              '54981234', NULL,          'ADMIN'),
('Admin',         'admin@admin.com',                    '123456',   NULL,          'USER'),
('Kauany Santos', 'kauany@email.com',                   '123456',   '11992603359', 'USER');
GO

-- =============================================
-- Dados iniciais - ONGs
-- =============================================
INSERT INTO ong (nome, email, telefone, endereco, tipos_aceitos, horarios, aceita_coleta, restricoes) VALUES
('WWF Brasil',              'wwf@wwf.org.br',                          '6132248080', 'SHIS QI 5, Conjunto 16, Casa 1 - Brasília, DF',                              'roupa,alimento,eletronico', '08:00-12:00,14:00-18:00', 1, NULL),
('Instituto Ayrton Senna',  'contato@institutoayrtonsenna.org.br',     '1130530000', 'Rua Funchal, 538 - Vila Olímpia, São Paulo, SP',                             'roupa,material_escolar',   '09:00-17:00',             1, NULL),
('AACD',                    'aacd@aacd.org.br',                        '1121769000', 'Av. Prof. Ascendino Reis, 724 - Ibirapuera, São Paulo, SP',                  'cadeira_de_rodas,muleta',  '08:00-16:00',             0, 'Apenas equipamentos de mobilidade'),
('Médicos Sem Fronteiras',  'info@msf.org.br',                         '1130171000', 'Rua Voluntários da Pátria, 45 - Santana, São Paulo, SP',                    'medicamento,alimento',     '09:00-18:00',             1, 'Medicamentos dentro do prazo de validade'),
('Greenpeace Brasil',       'info@greenpeace.org',                     '2125093700', 'Rua Jardim Botânico, 1008 - Jardim Botânico, Rio de Janeiro, RJ',            'eletronico',               '10:00-16:00',             0, NULL),
('Cáritas Brasileira',      'caritas@caritas.org.br',                  '6132034620', 'SDS - Ed. Venâncio III, Sala 309 - Brasília, DF',                           'roupa,alimento,movel',     '08:00-17:00',             1, NULL),
('SOS Mata Atlântica',      'sos@sosma.org.br',                        '1130530000', 'Rua Manoel da Nóbrega, 456 - Paraíso, São Paulo, SP',                       'eletronico',               '09:00-15:00',             0, NULL);
GO
