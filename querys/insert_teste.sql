-- ============================================================================
-- 1. NOVAS RECEITAS PARA O USUARIO 1 (IDs 101 a 110)
-- ============================================================================
INSERT INTO receita (idAutor, idTipoPrato, tituloReceita, descricaoReceita, tempoPreparoMin, rendimentoQtd, rendimentoUnidade, urlImagem) VALUES
(1, 2, 'Frango ao Curry com Leite de Coco', 'Cubos de peito de frango bem temperados em molho cremoso e aromatico.\n\n1. Tempere o frango com sal, alho e acafrao.\n2. Doure os cubos no azeite com cebola picada.\n3. Adicione o leite de coco e cozinhe em fogo baixo por 15 minutos ate encorpar.', 30, 4, 'PESSOAS', 'https://cdn.dummyjson.com/recipe-images/16.webp'),
(1, 7, 'Salada Mediterranea de Grao de Bico', 'Refrescante e nutritiva, ideal para dias quentes.\n\n1. Misture grao de bico cozido, tomate e cebola roxa.\n2. Acrescente azeitonas verdes e queijo minas em cubos.\n3. Tempere com azeite extravirgem, limao, oregano e sal.', 15, 4, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/24.webp'),
(1, 11, 'Risoto de Limao Siciliano com Camarao', 'Arroz arborio cremoso com toque citrico e camaroes salteados.\n\n1. Refogue cebola e arroz arborio na manteiga e adicione caldo aos poucos.\n2. Salteie os camaroes no azeite com alho e reserve.\n3. Finalize o risoto com suco de limao, parmesao e os camaroes.', 40, 3, 'PESSOAS', 'https://cdn.dummyjson.com/recipe-images/40.webp'),
(1, 23, 'Bolo Red Velvet com Cobertura Cremosa', 'Massa aveludada e umida com creme leve e levemente adocicado.\n\n1. Bata manteiga, acucar e ovos, alternando farinha, chocolate em po e leite.\n2. Asse a 180 graus por 35 minutos e espere esfriar.\n3. Cubra com requeijao cremoso batido com manteiga e acucar.', 65, 12, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/41.webp'),
(1, 32, 'Pizza Artesanal de Calabresa e Cebola', 'Massa crocante assada em alta temperatura com cobertura classica.\n\n1. Abra a massa fermentada e espalhe tomate.\n2. Cubra com mussarela, calabresa fatiada e cebola em rodelas.\n3. Asse a 250 graus por 12 minutos e finalize com oregano.', 85, 8, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/42.webp'),
(1, 36, 'Panqueca de Aveia e Banana Fit', 'Opcao saudavel sem acucar refinado para o cafe da manha.\n\n1. Amasse a banana madura e misture com ovo, aveia em flocos e canela.\n2. Despeje pequenas porcoes em frigideira antiaderente untada.\n3. Doure dos dois lados e sirva com mel.', 15, 2, 'PORCOES', NULL),
(1, 56, 'Curry Vegano de Grao de Bico e Espinafre', 'Prato rico em proteina vegetal e especiarias.\n\n1. Refogue cebola, alho e acafrao no azeite.\n2. Junte o grao de bico cozido, tomate e leite de coco e cozinhe por 20 minutos.\n3. Acrescente couve fatiada fina no final e misture ate murchar.', 35, 4, 'PESSOAS', 'https://cdn.dummyjson.com/recipe-images/43.webp'),
(1, 79, 'Bruschetta Caprese com Manjericao', 'Entrada rapida italiana com mussarela e manjericao fresco.\n\n1. Toste fatias de pao frances esfregadas com dente de alho.\n2. Disponha tomate picado, mussarela e folhas de manjericao.\n3. Regue com azeite extravirgem antes de servir.', 15, 6, 'PORCOES', NULL),
(1, 87, 'Smoothie Cremoso de Morango', 'Bebida gelada e antioxidante pronta em poucos minutos.\n\n1. Bata morangos congelados com iogurte natural e mel.\n2. Ajuste a textura com leite gelado.\n3. Sirva imediatamente em copos altos.', 5, 2, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/44.webp'),
(1, 98, 'Waffle Crocante de Baunilha', 'Massa leve por dentro e dourada por fora para o lanche da tarde.\n\n1. Misture farinha, acucar, fermento, leite, ovos e manteiga derretida.\n2. Despeje na maquina de waffle pre-aquecida.\n3. Asse ate dourar e sirva com mel.', 20, 6, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/45.webp');

-- ============================================================================
-- 2. NOVOS LIVROS DE RECEITA PARA O USUARIO 1 (IDs 101 a 103)
-- ============================================================================
INSERT INTO livro_receita (idDono, nomeLivro, descricaoLivro, urlCapa, dtCriacao) VALUES
(1, 'Jantares Especiais da Ana', 'Minhas receitas favoritas para receber amigos e familia.', 'https://cdn.dummyjson.com/recipe-images/16.webp', '2026-08-10'),
(1, 'Cafe da Manha e Lanches Rapidos', 'Opcoes praticas e saudaveis para comecar o dia.', 'https://cdn.dummyjson.com/recipe-images/28.webp', '2026-08-11'),
(1, 'Doces e Confeitaria Caseira', 'Bolos e sobremesas testadas e aprovadas.', NULL, '2026-08-12');

-- ============================================================================
-- 3. VINCULO DAS RECEITAS NOS LIVROS DO USUARIO 1 (Livro 1 + Livros 101..103)
-- ============================================================================
INSERT INTO receita_livro (idLivro, idReceita) VALUES
-- Coloca algumas das novas tambem no livro 1 ('Receitas da Familia Silva')
(1, 101), (1, 104), (1, 105),
-- Livro 101: Jantares Especiais da Ana (inclui a Feijoada id=1 + novas)
(101, 1), (101, 101), (101, 103), (101, 105), (101, 107),
-- Livro 102: Cafe da Manha e Lanches Rapidos
(102, 102), (102, 106), (102, 108), (102, 109), (102, 110),
-- Livro 103: Doces e Confeitaria Caseira
(103, 104);

-- ============================================================================
-- 4. TAGS PERSONALIZADAS DO USUARIO 1 E VINCULOS EM RECEITA_TAG
-- ============================================================================
INSERT INTO tag (idDono, nomeTag) VALUES
(1, 'Favoritas da Ana'),
(1, 'Jantar de Domingo'),
(1, 'Cafe da Manha Especial');

INSERT INTO receita_tag (idReceita, idTag) VALUES
(101, 13), (101, 45), (101, 101),
(102, 4), (102, 94), (102, 98),
(103, 10), (103, 85), (103, 102),
(104, 12), (104, 26), (104, 101),
(105, 13), (105, 36), (105, 102),
(106, 6), (106, 63), (106, 103),
(107, 3), (107, 4), (107, 94),
(108, 7), (108, 36), (108, 103),
(109, 20), (109, 99), (109, 103),
(110, 12), (110, 22), (110, 103);

-- ============================================================================
-- 5. INGREDIENTES DAS RECEITAS 101 a 110 (USANDO IDs REAIS DA SUA TABELA)
-- ============================================================================
INSERT INTO receita_ingrediente (idReceita, idIngrediente, idUnidade, quantidade) VALUES
-- 101: Frango ao Curry com Leite de Coco
(101, 33, 1, 500.00), (101, 74, 4, 200.00), (101, 80, 8, 1.00), (101, 8, 6, 1.00), (101, 76, 13, 1.00),
-- 102: Salada Mediterranea de Grao de Bico
(102, 6, 1, 300.00), (102, 7, 6, 2.00), (102, 9, 6, 1.00), (102, 54, 1, 100.00), (102, 71, 8, 3.00),
-- 103: Risoto de Limao Siciliano com Camarao
(103, 2, 1, 250.00), (103, 43, 1, 300.00), (103, 89, 6, 1.00), (103, 52, 1, 80.00), (103, 49, 8, 2.00),
-- 104: Bolo Red Velvet com Cobertura Cremosa
(104, 57, 7, 2.50), (104, 64, 7, 1.50), (104, 45, 6, 3.00), (104, 67, 8, 2.00), (104, 50, 1, 200.00),
-- 105: Pizza Artesanal de Calabresa e Cebola
(105, 57, 1, 400.00), (105, 7, 6, 3.00), (105, 51, 1, 250.00), (105, 36, 1, 200.00), (105, 8, 6, 1.00),
-- 106: Panqueca de Aveia e Banana Fit
(106, 91, 6, 2.00), (106, 45, 6, 2.00), (106, 63, 8, 4.00), (106, 81, 10, 1.00),
-- 107: Curry Vegano de Grao de Bico e Espinafre
(107, 6, 1, 250.00), (107, 19, 1, 100.00), (107, 74, 4, 200.00), (107, 10, 14, 3.00),
-- 108: Bruschetta Caprese com Manjericao
(108, 86, 6, 4.00), (108, 51, 1, 150.00), (108, 7, 6, 2.00), (108, 21, 18, 1.00),
-- 109: Smoothie Cremoso de Morango
(109, 93, 1, 200.00), (109, 56, 1, 170.00), (109, 66, 8, 1.00),
-- 110: Waffle Crocante de Baunilha
(110, 57, 7, 1.50), (110, 46, 7, 1.00), (110, 45, 6, 2.00), (110, 69, 8, 1.00), (110, 49, 8, 2.00);


-- ============================================================================
-- 1. RECEITAS PARA 10 USUARIOS ALEATORIOS (IDs 111 a 135)
-- Distribuicao:
--   User 7  (Gabriela): 3 receitas (111-113)
--   User 14 (Nathan):   2 receitas (114-115)
--   User 22 (Victor):   3 receitas (116-118)
--   User 31 (Giovanna): 2 receitas (119-120)
--   User 45 (Xenia):    3 receitas (121-123)
--   User 50 (Clarissa): 4 receitas (124-127)
--   User 63 (Rodrigo):  2 receitas (128-129)
--   User 72 (Flavia):   2 receitas (130-131)
--   User 84 (Sandra):   2 receitas (132-133)
--   User 95 (Daniela):  2 receitas (134-135)
-- ============================================================================
INSERT INTO receita (idAutor, idTipoPrato, tituloReceita, descricaoReceita, tempoPreparoMin, rendimentoQtd, rendimentoUnidade, urlImagem) VALUES
-- Usuario 7 (3 receitas: 111, 112, 113)
(7, 56, 'Kibe Assado de Abobora com Quinoa', 'Opcao vegana aromatica com hortela fresca e azeite.\n\n1. Cozinhe a abobora e amasse bem.\n2. Misture com aveia, cebola picada, hortela e sal.\n3. Leve ao forno a 180 graus por 35 minutos.', 50, 8, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/14.webp'),
(7, 7, 'Salada de Lentilha com Tomate e Manjericao', 'Salada fria nutritiva rica em proteina vegetal.\n\n1. Cozinhe o grao de bico ate ficar macio.\n2. Misture tomate picado, cebola roxa e manjericao.\n3. Tempere com azeite, limao e sal.', 25, 4, 'PORCOES', NULL),
(7, 30, 'Mousse Vegano de Chocolate com Abacate', 'Creme aveludado feito com abacate maduro e cacau.\n\n1. Bata a polpa do abacate com cacau em po e mel.\n2. Ajuste a textura com leite de coco.\n3. Gele por 2 horas antes de servir.', 15, 4, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/17.webp'),

-- Usuario 14 (2 receitas: 114, 115)
(14, 38, 'Omelete Proteico de Claras com Espinafre', 'Cafe da manha leve e rapido.\n\n1. Bata os ovos com couve picada fina e sal.\n2. Despeje na frigideira untada com manteiga.\n3. Recheie com queijo minas e dobre.', 12, 1, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/2.webp'),
(14, 98, 'Waffle Integral de Aveia e Banana', 'Sem acucar refinado, ideal para o pos-treino.\n\n1. Bata banana, ovos, aveia e leite no liquidificador.\n2. Adicione fermento e misture delicadamente.\n3. Asse na maquina de waffle ate dourar.', 20, 4, 'PORCOES', NULL),

-- Usuario 22 (3 receitas: 116, 117, 118)
(22, 62, 'Costela Suina Assada ao Molho Barbecue', 'Carne macia desmanchando com marinada defumada.\n\n1. Tempere o lombo suino com alho, paprica e sal.\n2. Asse coberto por 1 hora e meia a 180 graus.\n3. Pincele mel e doure por mais 15 minutos.', 110, 6, 'PESSOAS', 'https://cdn.dummyjson.com/recipe-images/8.webp'),
(22, 33, 'Burger Duplo de Picanha com Bacon', 'Blend artesanal suculento na chapa quente.\n\n1. Modele discos de picanha moida.\n2. Sele na chapa com sal grosso e cubra com cheddar.\n3. Sirva no pao com bacon crocante.', 25, 2, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/18.webp'),
(22, 47, 'Farofa Crocante de Bacon e Alho', 'Acompanhamento indispensavel para churrasco.\n\n1. Frite o bacon em cubos ate soltar a gordura.\n2. Doure o alho e a cebola.\n3. Adicione farinha de mandioca e mexa ate torrar.', 15, 6, 'PORCOES', NULL),

-- Usuario 31 (2 receitas: 119, 120)
(31, 12, 'Legumes Assados com Alecrim na Airfryer', 'Guarnicao pratica e saborosa em poucos minutos.\n\n1. Corte cenoura, abobrinha e batata doce em cubos.\n2. Tempere com azeite, alecrim e sal.\n3. Asse na airfryer a 200 graus por 20 minutos.', 25, 3, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/12.webp'),
(31, 43, 'Coxinha Fit de Mandioca Assada', 'Massa feita com mandioca cozida e empanada na aveia.\n\n1. Amasse a mandioca cozida com manteiga e sal.\n2. Recheie com frango desfiado.\n3. Passe na aveia e asse na airfryer ate dourar.', 40, 10, 'PORCOES', NULL),

-- Usuario 45 (3 receitas: 121, 122, 123)
(45, 44, 'Esfiha Fechada de Queijo com Oregano', 'Massa fofinha assada no forno convencional.\n\n1. Prepare a massa com farinha, leite morno e fermento.\n2. Abra discos, recheie com mussarela e oregano e feche em triangulo.\n3. Asse a 200 graus por 18 minutos.', 55, 16, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/6.webp'),
(45, 76, 'Tabule Tradicional com Hortela Fresca', 'Entrada refrescante arabe.\n\n1. Pique tomate, cebola roxa, salsinha e hortela.\n2. Tempere com bastante suco de limao e azeite.\n3. Sirva gelado.', 20, 4, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/34.webp'),
(45, 20, 'Pasta de Grao de Bico com Alho', 'Homus cremoso perfeito para servir com paes.\n\n1. Bata grao de bico cozido com alho, limao e azeite.\n2. Ajuste o sal e a consistencia com agua do cozimento.\n3. Finalize com paprica defumada.', 15, 6, 'PORCOES', NULL),

-- Usuario 50 (4 receitas: 124, 125, 126, 127)
(50, 23, 'Bolo de Chocolate Belga com Morangos', 'Massa intensa de cacau com cobertura cremosa.\n\n1. Bata ovos, acucar, manteiga e leite.\n2. Incorpore farinha, chocolate em po e fermento.\n3. Asse por 35 minutos e decore com morangos frescos.', 55, 12, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/21.webp'),
(50, 29, 'Pudim de Leite Ninho com Calda de Caramelo', 'Textura lisa e cremosa assada em banho-maria.\n\n1. Caramelize a forma com acucar.\n2. Bata leite condensado, leite e ovos.\n3. Asse em banho-maria por 1 hora e gele.', 75, 10, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/31.webp'),
(50, 24, 'Torta Banoffee na Travessa', 'Camadas de biscoito, doce de leite, banana e creme.\n\n1. Triture o biscoito maisena com manteiga para a base.\n2. Cubra com bananas fatiadas e creme de leite batido.\n3. Polvilhe canela e leve a geladeira.', 30, 8, 'PORCOES', NULL),
(50, 96, 'Trufa Caseira de Chocolate Meio Amargo', 'Docinho sofisticado para festas e presentes.\n\n1. Derreta chocolate meio amargo com creme de leite.\n2. Leve a geladeira ate firmar.\n3. Modele bolinhas e passe no cacau em po.', 40, 20, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/30.webp'),

-- Usuario 63 (2 receitas: 128, 129)
(63, 10, 'Penne ao Molho Quatro Queijos', 'Massa cremosa pronta em menos de meia hora.\n\n1. Cozinhe o macarrao ate ficar al dente.\n2. Derreta mussarela, parmesao e requeijao no creme de leite.\n3. Misture a massa e finalize com noz moscada.', 25, 3, 'PESSOAS', 'https://cdn.dummyjson.com/recipe-images/4.webp'),
(63, 11, 'Risoto de File Mignon com Champignon', 'Prato encorpado e elegante para o jantar.\n\n1. Sele tiras de file mignon na manteiga.\n2. Cozinhe o arroz arborio adicionando caldo aos poucos.\n3. Junte champignon, carne e parmesao.', 40, 3, 'PESSOAS', NULL),

-- Usuario 72 (2 receitas: 130, 131)
(72, 16, 'Suco Tropical de Maracuja com Laranja', 'Bebida natural refrescante rica em vitamina C.\n\n1. Esprema as laranjas e bata com polpa de maracuja.\n2. Adoce com mel a gosto.\n3. Sirva com bastante gelo.', 10, 3, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/9.webp'),
(72, 65, 'File de Tilapia Assado com Ervas', 'Peixe leve e suculento assado no papelote.\n\n1. Tempere os files com limao, alho e salsinha.\n2. Regue com azeite e feche no papel aluminio.\n3. Asse a 200 graus por 20 minutos.', 30, 2, 'PESSOAS', NULL),

-- Usuario 84 (2 receitas: 132, 133)
(84, 67, 'Moqueca de Camarao com Leite de Coco', 'Classico baiano perfumado com coentro e dende.\n\n1. Tempere os camaroes com limao e alho.\n2. Refogue tomate, cebola e pimentao.\n3. Junte camaroes, leite de coco e azeite de dende por 10 minutos.', 35, 4, 'PESSOAS', 'https://cdn.dummyjson.com/recipe-images/11.webp'),
(84, 28, 'Cocada Branca Cremosa de Colher', 'Doce tradicional feito com coco fresco.\n\n1. Cozinhe coco ralado com leite condensado e leite de coco.\n2. Mexa em fogo baixo ate desgrudar.\n3. Sirva em potinhos.', 25, 8, 'PORCOES', NULL),

-- Usuario 95 (2 receitas: 134, 135)
(95, 34, 'Wrap Integral de Frango Cremoso', 'Lanche pratico e rapido para levar na bolsa.\n\n1. Misture frango desfiado com requeijao e cenoura ralada.\n2. Espalhe sobre o pao folha com alface.\n3. Enrole firme e corte ao meio.', 15, 2, 'PORCOES', 'https://cdn.dummyjson.com/recipe-images/13.webp'),
(95, 85, 'Overnight Oats de Morango e Mel', 'Cafe da manha preparado na noite anterior.\n\n1. Misture aveia em flocos, iogurte natural e mel em um pote.\n2. Adicione morangos picados.\n3. Deixe na geladeira durante a noite.', 10, 1, 'PORCOES', NULL);


-- ============================================================================
-- 2. LIVROS DE RECEITA PARA ESSES 10 USUARIOS (IDs 104 a 116)
-- ============================================================================
INSERT INTO livro_receita (idDono, nomeLivro, descricaoLivro, urlCapa, dtCriacao) VALUES
(7,  'Selecao Vegana da Gabi', 'Pratos 100% vegetais testados em casa.', 'https://cdn.dummyjson.com/recipe-images/14.webp', '2026-08-15'),
(14, 'Cafe Reforcado do Nathan', 'Receitas rapidas antes do treino.', 'https://cdn.dummyjson.com/recipe-images/2.webp', '2026-08-16'),
(22, 'Brassa e Fumaca do Victor', 'Cortes e acompanhamentos de churrasco.', 'https://cdn.dummyjson.com/recipe-images/8.webp', '2026-08-17'),
(31, 'Tudo na Airfryer da Gi', 'Praticidade sem sujeira na cozinha.', 'https://cdn.dummyjson.com/recipe-images/12.webp', '2026-08-18'),
(45, 'Sabores Arabes da Xenia', 'Receitas tradicionais da familia.', 'https://cdn.dummyjson.com/recipe-images/6.webp', '2026-08-19'),
(50, 'Confeitaria Fina da Clarissa', 'Bolos, tortas e doces especiais.', 'https://cdn.dummyjson.com/recipe-images/21.webp', '2026-08-20'),
(50, 'Sobremesas Geladas da Clarissa', 'Doces perfeitos para servir gelados.', NULL, '2026-08-21'),
(63, 'Noite Italiana do Rodrigo', 'Massas e risotos cremosos.', 'https://cdn.dummyjson.com/recipe-images/4.webp', '2026-08-22'),
(72, 'Leve e Saudavel da Flavia', 'Refeicoes leves para o dia a dia.', NULL, '2026-08-23'),
(84, 'Tempero da Bahia da Sandra', 'Frutos do mar e doces tipicos.', 'https://cdn.dummyjson.com/recipe-images/11.webp', '2026-08-24'),
(95, 'Marmitas e Lanches da Dani', 'Opcoes rapidas para a rotina corrida.', 'https://cdn.dummyjson.com/recipe-images/13.webp', '2026-08-25');


-- ============================================================================
-- 3. VINCULO RECEITA_LIVRO (Livros novos 104 a 114 + livros antigos deles)
-- ============================================================================
INSERT INTO receita_livro (idLivro, idReceita) VALUES
-- User 7 (livro antigo 7 + novo 104)
(7, 111), (104, 7), (104, 111), (104, 112), (104, 113),
-- User 14 (livro antigo 14 + novo 105)
(14, 114), (105, 14), (105, 114), (105, 115),
-- User 22 (livro antigo 22 + novo 106)
(22, 116), (106, 22), (106, 116), (106, 117), (106, 118),
-- User 31 (livro antigo 31 + novo 107)
(31, 119), (107, 31), (107, 119), (107, 120),
-- User 45 (livro antigo 45 + novo 108)
(45, 121), (108, 45), (108, 121), (108, 122), (108, 123),
-- User 50 (livro antigo 50 + novos 109 e 110)
(50, 124), (109, 124), (109, 126), (109, 127), (110, 125), (110, 126),
-- User 63 (livro antigo 63 + novo 111)
(63, 128), (111, 63), (111, 128), (111, 129),
-- User 72 (livro antigo 72 + novo 112)
(72, 130), (112, 72), (112, 130), (112, 131),
-- User 84 (livro antigo 84 + novo 113)
(84, 132), (113, 84), (113, 132), (113, 133),
-- User 95 (livro antigo 95 + novo 114)
(95, 134), (114, 95), (114, 134), (114, 135);


-- ============================================================================
-- 4. TAGS PERSONALIZADAS E VINCULOS EM RECEITA_TAG (IDs 104 a 111)
-- ============================================================================
INSERT INTO tag (idDono, nomeTag) VALUES
(7,  '100% Vegetal'),
(22, 'Churrasco Raiz'),
(31, 'Sem Oleo na Airfryer'),
(45, 'Culinaria Arabe Caseira'),
(50, 'Doces da Clarissa'),
(63, 'Massas do Rodrigo'),
(84, 'Receitas da Bahia'),
(95, 'Pratico da Semana');

INSERT INTO receita_tag (idReceita, idTag) VALUES
(111, 3), (111, 104),
(112, 3), (112, 94), (112, 104),
(113, 3), (113, 12),
(114, 6), (114, 66),
(115, 6), (115, 22),
(116, 15), (116, 105),
(117, 44), (117, 105),
(118, 13), (118, 105),
(119, 55), (119, 106),
(120, 55), (120, 6), (120, 106),
(121, 40), (121, 107),
(122, 40), (122, 99), (122, 107),
(123, 3), (123, 40),
(124, 12), (124, 26), (124, 108),
(125, 12), (125, 89), (125, 108),
(126, 12), (126, 20), (126, 108),
(127, 12), (127, 10), (127, 108),
(128, 36), (128, 97), (128, 109),
(129, 10), (129, 36), (129, 109),
(130, 20), (130, 99),
(131, 6), (131, 98),
(132, 50), (132, 85), (132, 110),
(133, 12), (133, 50), (133, 110),
(134, 7), (134, 25), (134, 111),
(135, 6), (135, 22), (135, 111);


-- ============================================================================
-- 5. INGREDIENTES DAS RECEITAS 111 a 135 (USANDO IDs REAIS DA SUA TABELA)
-- ============================================================================
INSERT INTO receita_ingrediente (idReceita, idIngrediente, idUnidade, quantidade) VALUES
-- User 7 (111-113)
(111, 63, 1, 150.00), (111, 26, 19, 1.00), (111, 8, 6, 1.00), (111, 71, 8, 2.00),
(112, 6, 1, 250.00), (112, 7, 6, 2.00), (112, 9, 6, 1.00), (112, 21, 18, 1.00),
(113, 94, 6, 2.00), (113, 67, 8, 3.00), (113, 66, 8, 2.00), (113, 74, 4, 100.00),

-- User 14 (114-115)
(114, 45, 6, 3.00), (114, 19, 17, 2.00), (114, 54, 1, 50.00), (114, 49, 8, 1.00),
(115, 91, 6, 2.00), (115, 45, 6, 2.00), (115, 63, 7, 1.00), (115, 69, 9, 1.00),

-- User 22 (116-118)
(116, 35, 2, 1.20), (116, 10, 14, 4.00), (116, 79, 8, 2.00), (116, 66, 8, 3.00),
(117, 27, 1, 400.00), (117, 55, 15, 4.00), (117, 37, 1, 100.00), (117, 77, 13, 2.00),
(118, 37, 1, 200.00), (118, 58, 1, 250.00), (118, 10, 14, 3.00), (118, 8, 6, 1.00),

-- User 31 (119-120)
(119, 14, 6, 2.00), (119, 15, 6, 1.00), (119, 12, 6, 1.00), (119, 25, 18, 2.00),
(120, 13, 1, 400.00), (120, 33, 1, 250.00), (120, 63, 1, 80.00), (120, 49, 8, 1.00),

-- User 45 (121-123)
(121, 57, 1, 400.00), (121, 46, 4, 200.00), (121, 70, 28, 1.00), (121, 51, 1, 250.00),
(122, 7, 6, 3.00), (122, 9, 6, 1.00), (122, 26, 19, 1.00), (122, 89, 6, 2.00),
(123, 6, 1, 300.00), (123, 10, 14, 2.00), (123, 71, 8, 3.00), (123, 79, 9, 1.00),

-- User 50 (124-127 - 4 receitas, 4 ingredientes cada)
(124, 57, 7, 2.00), (124, 67, 7, 1.00), (124, 45, 6, 3.00), (124, 93, 1, 200.00),
(125, 48, 20, 1.00), (125, 46, 4, 400.00), (125, 45, 6, 3.00), (125, 64, 7, 1.00),
(126, 88, 22, 1.00), (126, 91, 6, 4.00), (126, 47, 21, 1.00), (126, 81, 10, 1.00),
(127, 68, 1, 300.00), (127, 47, 21, 1.00), (127, 49, 8, 1.00), (127, 67, 8, 3.00),

-- User 63 (128-129)
(128, 84, 1, 300.00), (128, 51, 1, 100.00), (128, 52, 1, 80.00), (128, 47, 21, 1.00),
(129, 2, 7, 2.00), (129, 28, 1, 300.00), (129, 99, 1, 120.00), (129, 49, 8, 2.00),

-- User 72 (130-131)
(130, 90, 6, 4.00), (130, 95, 6, 2.00), (130, 66, 8, 2.00),
(131, 39, 1, 400.00), (131, 89, 6, 1.00), (131, 23, 19, 1.00), (131, 71, 8, 2.00),

-- User 84 (132-133)
(132, 43, 1, 500.00), (132, 74, 4, 200.00), (132, 73, 8, 2.00), (132, 22, 19, 1.00),
(133, 75, 1, 250.00), (133, 48, 20, 1.00), (133, 74, 4, 100.00),

-- User 95 (134-135)
(134, 33, 1, 250.00), (134, 50, 8, 3.00), (134, 14, 6, 1.00), (134, 20, 17, 4.00),
(135, 63, 8, 4.00), (135, 56, 1, 150.00), (135, 93, 1, 100.00), (135, 66, 8, 1.00);