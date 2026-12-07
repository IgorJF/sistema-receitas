#Estatisticas de Registros do Sistema
SELECT
    (SELECT COUNT(*) FROM usuario) AS totalUsuarios,
    (SELECT COUNT(*) FROM receita) AS totalReceitas,
    (SELECT COUNT(*) FROM livro_receita) AS totalLivros,
    (SELECT COUNT(*) FROM ingrediente) AS totalIngredientes,
    (SELECT COUNT(*) FROM tag) AS totalTags,
    (SELECT COUNT(*) FROM tipo_prato) AS totalTiposPrato;
    
#Ranking dos usuarios com mais receitas e livros cadastrados
SELECT
    u.idUsuario,
    u.nomeUsuario,
    u.emailUsuario,
    COUNT(DISTINCT r.idReceita) AS qtdReceitas,
    COUNT(DISTINCT lr.idLivro) AS qtdLivros,
    ROUND(AVG(r.tempoPreparoMin), 1) AS mediaTempoPreparoMin
FROM usuario u
LEFT JOIN receita r ON r.idAutor = u.idUsuario
LEFT JOIN livro_receita lr ON lr.idDono = u.idUsuario
GROUP BY u.idUsuario, u.nomeUsuario, u.emailUsuario
ORDER BY qtdReceitas DESC, qtdLivros DESC, u.nomeUsuario ASC
LIMIT 15;

#Receitas por tipo de prato
SELECT
    tp.idTipoPrato,
    tp.nomeTipoPrato,
    COUNT(r.idReceita) AS totalReceitas,
    MIN(r.tempoPreparoMin) AS maisRapidaMin,
    MAX(r.tempoPreparoMin) AS maisDemoradaMin,
    ROUND(AVG(r.tempoPreparoMin), 0) AS tempoMedioMin
FROM tipo_prato tp
LEFT JOIN receita r ON r.idTipoPrato = tp.idTipoPrato
GROUP BY tp.idTipoPrato, tp.nomeTipoPrato
HAVING totalReceitas > 0
ORDER BY totalReceitas DESC, tp.nomeTipoPrato ASC;


#Tags mais usadas
SELECT
    t.idTag,
    t.nomeTag,
    CASE WHEN t.idDono IS NULL THEN 'Global' ELSE 'Personalizada' END AS escopo,
    COUNT(rt.idReceita) AS totalReceitas
FROM tag t
JOIN receita_tag rt ON rt.idTag = t.idTag
GROUP BY t.idTag, t.nomeTag, escopo
ORDER BY totalReceitas DESC, t.nomeTag ASC
LIMIT 20;