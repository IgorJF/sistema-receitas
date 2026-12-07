-- 1. LIVROS DE RECEITA DA ANA (idDono = 1, nomeLivro)
INSERT INTO livro_receita (idDono, nomeLivro, descricaoLivro, urlCapa) VALUES
(1, 'Jantares Especiais da Ana', 'Minhas receitas favoritas para receber amigos e familia.', 'https://cdn.dummyjson.com/recipe-images/16.webp'),
(1, 'Cafe da Manha e Lanches Rapidos', 'Opcoes praticas e saudaveis para comecar o dia.', 'https://cdn.dummyjson.com/recipe-images/28.webp'),
(1, 'Doces e Confeitaria Caseira', 'Bolos e sobremesas testadas e aprovadas.', NULL);

-- Vincula as receitas aos livros da Ana (inclui a Feijoada que ja era dela + as novas)
INSERT INTO receita_livro (idLivro, idReceita)
SELECT l.idLivro, r.idReceita
FROM livro_receita l
JOIN receita r ON r.idAutor = 1
WHERE l.idDono = 1 AND l.nomeLivro = 'Jantares Especiais da Ana'
  AND r.tituloReceita IN (
    'Feijoada Completa Tradicional',
    'Frango ao Curry com Leite de Coco',
    'Risoto de Limao Siciliano com Camarao',
    'Pizza Artesanal de Calabresa e Cebola',
    'Curry Vegano de Lentilha e Espinafre'
  );

INSERT INTO receita_livro (idLivro, idReceita)
SELECT l.idLivro, r.idReceita
FROM livro_receita l
JOIN receita r ON r.idAutor = 1
WHERE l.idDono = 1 AND l.nomeLivro = 'Cafe da Manha e Lanches Rapidos'
  AND r.tituloReceita IN (
    'Panqueca de Aveia e Banana Fit',
    'Bruschetta Caprese com Reducao de Balsamico',
    'Smoothie Cremoso de Frutas Vermelhas',
    'Waffle Crocante de Baunilha'
  );

INSERT INTO receita_livro (idLivro, idReceita)
SELECT l.idLivro, r.idReceita
FROM livro_receita l
JOIN receita r ON r.idAutor = 1
WHERE l.idDono = 1 AND l.nomeLivro = 'Doces e Confeitaria Caseira'
  AND r.tituloReceita = 'Bolo Red Velvet com Cobertura de Cream Cheese';


-- 2. TAGS PERSONALIZADAS DA ANA (idDono = 1) E VINCULOS EM RECEITA_TAG
INSERT INTO tag (idDono, nomeTag) VALUES
(1, 'Favoritas da Ana'),
(1, 'Jantar de Domingo'),
(1, 'Cafe da Manha Especial');

-- Vincula tanto tags globais (1..10) quanto as tags personalizadas da Ana
INSERT INTO receita_tag (idReceita, idTag)
SELECT r.idReceita, t.idTag
FROM receita r
JOIN tag t
WHERE r.idAutor = 1 AND (
    (r.tituloReceita = 'Frango ao Curry com Leite de Coco' AND (t.idTag IN (1, 2) OR (t.idDono = 1 AND t.nomeTag = 'Favoritas da Ana')))
 OR (r.tituloReceita = 'Salada Mediterranea de Grao de Bico' AND t.idTag IN (3, 4))
 OR (r.tituloReceita = 'Risoto de Limao Siciliano com Camarao' AND (t.idTag IN (2, 5) OR (t.idDono = 1 AND t.nomeTag = 'Jantar de Domingo')))
 OR (r.tituloReceita = 'Bolo Red Velvet com Cobertura de Cream Cheese' AND (t.idTag IN (6, 7) OR (t.idDono = 1 AND t.nomeTag = 'Favoritas da Ana')))
 OR (r.tituloReceita = 'Pizza Artesanal de Calabresa e Cebola' AND (t.idTag IN (1, 8) OR (t.idDono = 1 AND t.nomeTag = 'Jantar de Domingo')))
 OR (r.tituloReceita = 'Panqueca de Aveia e Banana Fit' AND (t.idTag IN (3, 4) OR (t.idDono = 1 AND t.nomeTag = 'Cafe da Manha Especial')))
 OR (r.tituloReceita = 'Curry Vegano de Lentilha e Espinafre' AND t.idTag IN (3, 9))
 OR (r.tituloReceita = 'Bruschetta Caprese com Reducao de Balsamico' AND t.idTag IN (1, 3))
 OR (r.tituloReceita = 'Smoothie Cremoso de Frutas Vermelhas' AND (t.idTag IN (3, 4) OR (t.idDono = 1 AND t.nomeTag = 'Cafe da Manha Especial')))
 OR (r.tituloReceita = 'Waffle Crocante de Baunilha' AND (t.idTag IN (6, 10) OR (t.idDono = 1 AND t.nomeTag = 'Cafe da Manha Especial')))
);


-- 3. CATEGORIA, UNIDADES E INGREDIENTES (USANDO OS EXISTENTES OU CRIANDO PARA idDono = 1)
INSERT IGNORE INTO categoria_ingrediente (idDono, nomeCategoria) VALUES (1, 'Despensa da Ana');

INSERT IGNORE INTO unidade_medida (idDono, nomeUnidade, siglaUnidade) VALUES
(1, 'Grama', 'g'),
(1, 'Mililitro', 'ml'),
(1, 'Xicara', 'xic'),
(1, 'Colher de Sopa', 'cs'),
(1, 'Unidade', 'un'),
(1, 'A Gosto', 'ag');

-- Insere os ingredientes caso nao existam no banco global (idDono IS NULL) nem no da Ana (idDono = 1)
INSERT INTO ingrediente (idCategoria, idDono, nomeIngrediente)
SELECT (SELECT MIN(idCategoria) FROM categoria_ingrediente), 1, lista.nome
FROM (
  SELECT 'Peito de Frango' AS nome UNION ALL SELECT 'Leite de Coco' UNION ALL SELECT 'Curry em Po' UNION ALL
  SELECT 'Cebola' UNION ALL SELECT 'Alho' UNION ALL SELECT 'Azeite de Oliva' UNION ALL SELECT 'Sal' UNION ALL
  SELECT 'Grao de Bico' UNION ALL SELECT 'Pepino' UNION ALL SELECT 'Tomate Cereja' UNION ALL SELECT 'Queijo Feta' UNION ALL
  SELECT 'Arroz Arborio' UNION ALL SELECT 'Camarao Limpo' UNION ALL SELECT 'Limao Siciliano' UNION ALL SELECT 'Queijo Parmesao' UNION ALL
  SELECT 'Farinha de Trigo' UNION ALL SELECT 'Acucar' UNION ALL SELECT 'Ovo' UNION ALL SELECT 'Manteiga' UNION ALL
  SELECT 'Cream Cheese' UNION ALL SELECT 'Cacau em Po' UNION ALL SELECT 'Mussarela' UNION ALL SELECT 'Calabresa' UNION ALL
  SELECT 'Molho de Tomate' UNION ALL SELECT 'Banana' UNION ALL SELECT 'Aveia em Flocos' UNION ALL SELECT 'Canela em Po' UNION ALL
  SELECT 'Lentilha' UNION ALL SELECT 'Espinafre' UNION ALL SELECT 'Pao Italiano' UNION ALL SELECT 'Mussarela de Bufala' UNION ALL
  SELECT 'Manjericao' UNION ALL SELECT 'Morango' UNION ALL SELECT 'Iogurte Natural' UNION ALL SELECT 'Mel' UNION ALL
  SELECT 'Leite' UNION ALL SELECT 'Fermento em Po' UNION ALL SELECT 'Essencia de Baunilha'
) AS lista
WHERE NOT EXISTS (
  SELECT 1 FROM ingrediente i
  WHERE i.nomeIngrediente = lista.nome AND (i.idDono IS NULL OR i.idDono = 1)
);


-- 4. INGREDIENTES DAS RECEITAS DA ANA (receita_ingrediente)
INSERT INTO receita_ingrediente (idReceita, idIngrediente, idUnidade, quantidade)
SELECT
  r.idReceita,
  (SELECT MIN(i.idIngrediente) FROM ingrediente i WHERE i.nomeIngrediente = dados.ing AND (i.idDono IS NULL OR i.idDono = 1)),
  (SELECT MIN(u.idUnidade) FROM unidade_medida u WHERE u.siglaUnidade = dados.sig AND (u.idDono IS NULL OR u.idDono = 1)),
  dados.qtd
FROM (
  -- 1. Frango ao Curry
  SELECT 'Frango ao Curry com Leite de Coco' AS rec, 'Peito de Frango' AS ing, 'g' AS sig, 500.00 AS qtd UNION ALL
  SELECT 'Frango ao Curry com Leite de Coco', 'Leite de Coco', 'ml', 200.00 UNION ALL
  SELECT 'Frango ao Curry com Leite de Coco', 'Curry em Po', 'cs', 1.00 UNION ALL
  SELECT 'Frango ao Curry com Leite de Coco', 'Cebola', 'un', 1.00 UNION ALL
  SELECT 'Frango ao Curry com Leite de Coco', 'Sal', 'ag', 1.00 UNION ALL

  -- 2. Salada Mediterranea
  SELECT 'Salada Mediterranea de Grao de Bico', 'Grao de Bico', 'g', 300.00 UNION ALL
  SELECT 'Salada Mediterranea de Grao de Bico', 'Pepino', 'un', 1.00 UNION ALL
  SELECT 'Salada Mediterranea de Grao de Bico', 'Tomate Cereja', 'g', 150.00 UNION ALL
  SELECT 'Salada Mediterranea de Grao de Bico', 'Queijo Feta', 'g', 100.00 UNION ALL
  SELECT 'Salada Mediterranea de Grao de Bico', 'Azeite de Oliva', 'cs', 3.00 UNION ALL

  -- 3. Risoto de Limao Siciliano
  SELECT 'Risoto de Limao Siciliano com Camarao', 'Arroz Arborio', 'g', 250.00 UNION ALL
  SELECT 'Risoto de Limao Siciliano com Camarao', 'Camarao Limpo', 'g', 300.00 UNION ALL
  SELECT 'Risoto de Limao Siciliano com Camarao', 'Limao Siciliano', 'un', 1.00 UNION ALL
  SELECT 'Risoto de Limao Siciliano com Camarao', 'Queijo Parmesao', 'g', 80.00 UNION ALL
  SELECT 'Risoto de Limao Siciliano com Camarao', 'Manteiga', 'cs', 2.00 UNION ALL

  -- 4. Bolo Red Velvet
  SELECT 'Bolo Red Velvet com Cobertura de Cream Cheese', 'Farinha de Trigo', 'xic', 2.50 UNION ALL
  SELECT 'Bolo Red Velvet com Cobertura de Cream Cheese', 'Acucar', 'xic', 1.50 UNION ALL
  SELECT 'Bolo Red Velvet com Cobertura de Cream Cheese', 'Ovo', 'un', 3.00 UNION ALL
  SELECT 'Bolo Red Velvet com Cobertura de Cream Cheese', 'Cacau em Po', 'cs', 2.00 UNION ALL
  SELECT 'Bolo Red Velvet com Cobertura de Cream Cheese', 'Cream Cheese', 'g', 300.00 UNION ALL

  -- 5. Pizza de Calabresa
  SELECT 'Pizza Artesanal de Calabresa e Cebola', 'Farinha de Trigo', 'g', 400.00 UNION ALL
  SELECT 'Pizza Artesanal de Calabresa e Cebola', 'Molho de Tomate', 'ml', 150.00 UNION ALL
  SELECT 'Pizza Artesanal de Calabresa e Cebola', 'Mussarela', 'g', 250.00 UNION ALL
  SELECT 'Pizza Artesanal de Calabresa e Cebola', 'Calabresa', 'g', 200.00 UNION ALL
  SELECT 'Pizza Artesanal de Calabresa e Cebola', 'Cebola', 'un', 1.00 UNION ALL

  -- 6. Panqueca Fit
  SELECT 'Panqueca de Aveia e Banana Fit', 'Banana', 'un', 2.00 UNION ALL
  SELECT 'Panqueca de Aveia e Banana Fit', 'Ovo', 'un', 2.00 UNION ALL
  SELECT 'Panqueca de Aveia e Banana Fit', 'Aveia em Flocos', 'cs', 4.00 UNION ALL
  SELECT 'Panqueca de Aveia e Banana Fit', 'Canela em Po', 'ag', 1.00 UNION ALL

  -- 7. Curry Vegano de Lentilha
  SELECT 'Curry Vegano de Lentilha e Espinafre', 'Lentilha', 'g', 250.00 UNION ALL
  SELECT 'Curry Vegano de Lentilha e Espinafre', 'Espinafre', 'g', 100.00 UNION ALL
  SELECT 'Curry Vegano de Lentilha e Espinafre', 'Curry em Po', 'cs', 1.50 UNION ALL
  SELECT 'Curry Vegano de Lentilha e Espinafre', 'Alho', 'un', 3.00 UNION ALL

  -- 8. Bruschetta Caprese
  SELECT 'Bruschetta Caprese com Reducao de Balsamico', 'Pao Italiano', 'un', 6.00 UNION ALL
  SELECT 'Bruschetta Caprese com Reducao de Balsamico', 'Mussarela de Bufala', 'g', 150.00 UNION ALL
  SELECT 'Bruschetta Caprese com Reducao de Balsamico', 'Tomate Cereja', 'g', 150.00 UNION ALL
  SELECT 'Bruschetta Caprese com Reducao de Balsamico', 'Manjericao', 'ag', 1.00 UNION ALL

  -- 9. Smoothie de Frutas Vermelhas
  SELECT 'Smoothie Cremoso de Frutas Vermelhas', 'Morango', 'g', 200.00 UNION ALL
  SELECT 'Smoothie Cremoso de Frutas Vermelhas', 'Iogurte Natural', 'ml', 170.00 UNION ALL
  SELECT 'Smoothie Cremoso de Frutas Vermelhas', 'Mel', 'cs', 1.00 UNION ALL

  -- 10. Waffle de Baunilha
  SELECT 'Waffle Crocante de Baunilha', 'Farinha de Trigo', 'xic', 1.50 UNION ALL
  SELECT 'Waffle Crocante de Baunilha', 'Leite', 'xic', 1.00 UNION ALL
  SELECT 'Waffle Crocante de Baunilha', 'Ovo', 'un', 2.00 UNION ALL
  SELECT 'Waffle Crocante de Baunilha', 'Fermento em Po', 'cs', 1.00 UNION ALL
  SELECT 'Waffle Crocante de Baunilha', 'Essencia de Baunilha', 'cs', 1.00
) AS dados
JOIN receita r ON r.tituloReceita = dados.rec AND r.idAutor = 1;