-- 1. USUARIO
CREATE TABLE usuario (
    idUsuario INT AUTO_INCREMENT,
    nomeUsuario VARCHAR(120) NOT NULL,
    emailUsuario VARCHAR(180) NOT NULL,
    senhaUsuario VARCHAR(255) NOT NULL,
    dtCadastro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    urlAvatar VARCHAR(255),

    CONSTRAINT pk_usuario PRIMARY KEY (idUsuario),
    CONSTRAINT uk_usuario_email UNIQUE (emailUsuario)
);

-- 2. TIPO_PRATO
CREATE TABLE tipo_prato (
    idTipoPrato INT AUTO_INCREMENT,
    nomeTipoPrato VARCHAR(60) NOT NULL,

    CONSTRAINT pk_tipo_prato PRIMARY KEY (idTipoPrato),
    CONSTRAINT uk_tipo_prato_nome UNIQUE (nomeTipoPrato)
);

-- 3. RECEITA
CREATE TABLE receita (
    idReceita INT AUTO_INCREMENT,
    idAutor INT NOT NULL,
    idTipoPrato INT NOT NULL,
    tituloReceita VARCHAR(150) NOT NULL,
    descricaoReceita TEXT,
    tempoPreparoMin INT,
    rendimentoQtd INT,
    rendimentoUnidade VARCHAR(30),
    urlImagem VARCHAR(255),
    dtCriacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_receita PRIMARY KEY (idReceita),

    CONSTRAINT fk_receita_usuario
        FOREIGN KEY (idAutor)
        REFERENCES usuario(idUsuario),

    CONSTRAINT fk_receita_tipo_prato
        FOREIGN KEY (idTipoPrato)
        REFERENCES tipo_prato(idTipoPrato)
);

-- 4. LIVRO_RECEITA
CREATE TABLE livro_receita (
    idLivro INT AUTO_INCREMENT,
    idDono INT NOT NULL,
    nomeLivro VARCHAR(120) NOT NULL,
    descricaoLivro TEXT,
    urlCapa VARCHAR(255),
    dtCriacao DATE NOT NULL DEFAULT (CURRENT_DATE),

    CONSTRAINT pk_livro_receita PRIMARY KEY (idLivro),

    CONSTRAINT fk_livro_usuario
        FOREIGN KEY (idDono)
        REFERENCES usuario(idUsuario)
);

-- 5. TAG
CREATE TABLE tag (
    idTag INT AUTO_INCREMENT,
    nomeTag VARCHAR(50) NOT NULL,

    CONSTRAINT pk_tag PRIMARY KEY (idTag),
    CONSTRAINT uk_tag_nome UNIQUE (nomeTag)
);

-- 6. RECEITA_TAG
CREATE TABLE receita_tag (
    idReceita INT NOT NULL,
    idTag INT NOT NULL,

    CONSTRAINT pk_receita_tag PRIMARY KEY (idReceita, idTag),

    CONSTRAINT fk_receita_tag_receita
        FOREIGN KEY (idReceita)
        REFERENCES receita(idReceita)
        ON DELETE CASCADE,

    CONSTRAINT fk_receita_tag_tag
        FOREIGN KEY (idTag)
        REFERENCES tag(idTag)
        ON DELETE CASCADE
);

-- 7. CATEGORIA_INGREDIENTE
CREATE TABLE categoria_ingrediente (
    idCategoria INT AUTO_INCREMENT,
    nomeCategoria VARCHAR(60) NOT NULL,

    CONSTRAINT pk_categoria_ingrediente PRIMARY KEY (idCategoria),
    CONSTRAINT uk_categoria_ingrediente_nome UNIQUE (nomeCategoria)
);

-- 8. INGREDIENTE
CREATE TABLE ingrediente (
    idIngrediente INT AUTO_INCREMENT,
    idCategoria INT,
    idDono INT NULL,
    nomeIngrediente VARCHAR(100) NOT NULL,

    CONSTRAINT pk_ingrediente PRIMARY KEY (idIngrediente),

    CONSTRAINT fk_ingrediente_categoria
        FOREIGN KEY (idCategoria)
        REFERENCES categoria_ingrediente(idCategoria),

    CONSTRAINT fk_ingrediente_usuario
        FOREIGN KEY (idDono)
        REFERENCES usuario(idUsuario)
);

-- 9. UNIDADE_MEDIDA
CREATE TABLE unidade_medida (
    idUnidade INT AUTO_INCREMENT,
    nomeUnidade VARCHAR(40) NOT NULL,
    siglaUnidade VARCHAR(15) NOT NULL,

    CONSTRAINT pk_unidade_medida PRIMARY KEY (idUnidade),
    CONSTRAINT uk_unidade_medida_sigla UNIQUE (siglaUnidade)
);

-- 10. RECEITA_INGREDIENTE
CREATE TABLE receita_ingrediente (
    idReceitaIngrediente INT AUTO_INCREMENT,
    idReceita INT NOT NULL,
    idIngrediente INT NOT NULL,
    idUnidade INT NOT NULL,
    quantidade DECIMAL(10,2) NOT NULL,

    CONSTRAINT pk_receita_ingrediente
        PRIMARY KEY (idReceitaIngrediente),

    CONSTRAINT fk_receita_ingrediente_receita
        FOREIGN KEY (idReceita)
        REFERENCES receita(idReceita)
        ON DELETE CASCADE,

    CONSTRAINT fk_receita_ingrediente_ingrediente
        FOREIGN KEY (idIngrediente)
        REFERENCES ingrediente(idIngrediente),

    CONSTRAINT fk_receita_ingrediente_unidade
        FOREIGN KEY (idUnidade)
        REFERENCES unidade_medida(idUnidade)
);

-- 11. RECEITA_LIVRO
CREATE TABLE receita_livro (
    idLivro INT NOT NULL,
    idReceita INT NOT NULL,

    CONSTRAINT pk_receita_livro PRIMARY KEY (idLivro, idReceita),

    CONSTRAINT fk_receita_livro_livro
        FOREIGN KEY (idLivro)
        REFERENCES livro_receita(idLivro)
        ON DELETE CASCADE,

    CONSTRAINT fk_receita_livro_receita
        FOREIGN KEY (idReceita)
        REFERENCES receita(idReceita)
        ON DELETE CASCADE
);
