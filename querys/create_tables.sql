-- 1. USUARIO
CREATE TABLE usuario (
    idUsuario INTEGER NOT NULL AUTO_INCREMENT,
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
    idTipoPrato INTEGER NOT NULL AUTO_INCREMENT,
    idDono INTEGER NULL,
    nomeTipoPrato VARCHAR(60) NOT NULL,

    CONSTRAINT pk_tipo_prato PRIMARY KEY (idTipoPrato),
    CONSTRAINT uk_tipo_prato_nome UNIQUE (nomeTipoPrato, idDono),

    CONSTRAINT fk_tipo_prato_usuario
        FOREIGN KEY (idDono)
        REFERENCES usuario(idUsuario)
);

-- 3. RECEITA
CREATE TABLE receita (
    idReceita INTEGER NOT NULL AUTO_INCREMENT,
    idAutor INTEGER NOT NULL,
    idTipoPrato INTEGER NOT NULL,
    tituloReceita VARCHAR(150) NOT NULL,
    descricaoReceita TEXT,
    tempoPreparoMin INTEGER,
    rendimentoQtd INTEGER,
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
    idLivro INTEGER NOT NULL AUTO_INCREMENT,
    idDono INTEGER NOT NULL,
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
    idTag INTEGER NOT NULL AUTO_INCREMENT,
    idDono INTEGER NULL,
    nomeTag VARCHAR(50) NOT NULL,

    CONSTRAINT pk_tag PRIMARY KEY (idTag),
    CONSTRAINT uk_tag_nome UNIQUE (nomeTag, idDono),

    CONSTRAINT fk_tag_usuario
        FOREIGN KEY (idDono)
        REFERENCES usuario(idUsuario)
);

-- 6. RECEITA_TAG
CREATE TABLE receita_tag (
    idReceita INTEGER NOT NULL,
    idTag INTEGER NOT NULL,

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
    idCategoria INTEGER NOT NULL AUTO_INCREMENT,
    idDono INTEGER NULL,
    nomeCategoria VARCHAR(60) NOT NULL,

    CONSTRAINT pk_categoria_ingrediente PRIMARY KEY (idCategoria),
    CONSTRAINT uk_categoria_ingrediente_nome UNIQUE (nomeCategoria, idDono),

    CONSTRAINT fk_categoria_ingrediente_usuario
        FOREIGN KEY (idDono)
        REFERENCES usuario(idUsuario)
);

-- 8. INGREDIENTE
CREATE TABLE ingrediente (
    idIngrediente INTEGER NOT NULL AUTO_INCREMENT,
    idCategoria INTEGER,
    idDono INTEGER NULL,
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
    idUnidade INTEGER NOT NULL AUTO_INCREMENT,
    idDono INTEGER NULL,
    nomeUnidade VARCHAR(40) NOT NULL,
    siglaUnidade VARCHAR(15) NOT NULL,

    CONSTRAINT pk_unidade_medida PRIMARY KEY (idUnidade),
    CONSTRAINT uk_unidade_medida_sigla UNIQUE (siglaUnidade, idDono),

    CONSTRAINT fk_unidade_medida_usuario
        FOREIGN KEY (idDono)
        REFERENCES usuario(idUsuario)
);

-- 10. RECEITA_INGREDIENTE
CREATE TABLE receita_ingrediente (
    idReceitaIngrediente INTEGER NOT NULL AUTO_INCREMENT,
    idReceita INTEGER NOT NULL,
    idIngrediente INTEGER NOT NULL,
    idUnidade INTEGER NOT NULL,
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
    idLivro INTEGER NOT NULL,
    idReceita INTEGER NOT NULL,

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