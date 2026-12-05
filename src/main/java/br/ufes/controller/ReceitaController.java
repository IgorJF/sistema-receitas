package br.ufes.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufes.model.categoriaingrediente.CategoriaIngredienteDTO;
import br.ufes.model.categoriaingrediente.ICategoriaIngredienteService;
import br.ufes.model.ingrediente.IIngredienteService;
import br.ufes.model.ingrediente.IngredienteDTO;
import br.ufes.model.livroreceita.ILivroReceitaService;
import br.ufes.model.livroreceita.LivroReceitaDTO;
import br.ufes.model.receita.IReceitaService;
import br.ufes.model.receita.ReceitaDTO;
import br.ufes.model.receitaingrediente.IReceitaIngredienteService;
import br.ufes.model.receitaingrediente.ReceitaIngredienteDTO;
import br.ufes.model.tag.ITagService;
import br.ufes.model.tag.TagDTO;
import br.ufes.model.tipoprato.ITipoPratoService;
import br.ufes.model.tipoprato.TipoPratoDTO;
import br.ufes.model.unidademedida.IUnidadeMedidaService;
import br.ufes.model.unidademedida.UnidadeMedidaDTO;
import br.ufes.model.usuario.UsuarioDTO;

@Controller
public class ReceitaController {

    private final IReceitaService receitaService;
    private final ILivroReceitaService livroService;
    private final ITipoPratoService tipoPratoService;
    private final ITagService tagService;
    private final IReceitaIngredienteService receitaIngredienteService;
    private final IIngredienteService ingredienteService;
    private final ICategoriaIngredienteService categoriaService;
    private final IUnidadeMedidaService unidadeService;

    public ReceitaController(
            IReceitaService receitaService,
            ILivroReceitaService livroService,
            ITipoPratoService tipoPratoService,
            ITagService tagService,
            IReceitaIngredienteService receitaIngredienteService,
            IIngredienteService ingredienteService,
            ICategoriaIngredienteService categoriaService,
            IUnidadeMedidaService unidadeService) {

        this.receitaService = receitaService;
        this.livroService = livroService;
        this.tipoPratoService = tipoPratoService;
        this.tagService = tagService;
        this.receitaIngredienteService = receitaIngredienteService;
        this.ingredienteService = ingredienteService;
        this.categoriaService = categoriaService;
        this.unidadeService = unidadeService;
    }

    @GetMapping("/receitas")
    public String listar(HttpSession session, Model model) {

        UsuarioDTO logado =
                (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        List<ReceitaDTO> receitas =
                receitaService.listarPorAutor(logado.getIdUsuario());

        List<TipoPratoDTO> tiposPrato =
                tipoPratoService.listarVisiveisParaUsuario(logado.getIdUsuario());
        List<TagDTO> tags = tagService.listarVisiveisParaUsuario(logado.getIdUsuario());

        model.addAttribute("usuario", logado);
        model.addAttribute("receitas", receitas);
        model.addAttribute("tiposPrato", tiposPrato);
        model.addAttribute("tags", tags);
        model.addAttribute("nomesTipoPrato", mapearTiposPrato(tiposPrato));
        model.addAttribute("nomesTag", mapearTags(tags));
        model.addAttribute("livrosPorReceita",
                mapearLivrosPorReceita(logado.getIdUsuario()));

        return "receitas/lista";
    }

    @GetMapping("/receitas/{id}")
    public String detalhar(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado =
                (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        Optional<ReceitaDTO> receitaOpt =
                receitaService.buscarPorId(id);

        if (receitaOpt.isEmpty()
                || !receitaOpt.get().getIdAutor().equals(logado.getIdUsuario())) {

            redirectAttributes.addFlashAttribute(
                    "erro", "Receita não encontrada.");

            return "redirect:/receitas";
        }

        ReceitaDTO receita = receitaOpt.get();

        List<LivroReceitaDTO> livrosDaReceita = new ArrayList<>();

        for (LivroReceitaDTO livro : livroService.listarPorDono(logado.getIdUsuario())) {
            if (livro.getReceitaIds().contains(receita.getIdReceita())) {
                livrosDaReceita.add(livro);
            }
        }

        List<TagDTO> tagsDaReceita = new ArrayList<>();

        for (TagDTO tag : tagService.listarTodos()) {
            if (receita.getTagIds().contains(tag.getIdTag())) {
                tagsDaReceita.add(tag);
            }
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("receita", receita);
        model.addAttribute("tipoPrato",
                tipoPratoService.buscarPorId(receita.getIdTipoPrato()).orElse(null));
        model.addAttribute("tagsDaReceita", tagsDaReceita);
        model.addAttribute("livrosDaReceita", livrosDaReceita);
        carregarDadosIngredientes(model, receita.getIdReceita(), logado.getIdUsuario());
        carregarModoPreparo(model, receita.getDescricaoReceita());

        return "receitas/detalhe";
    }

    @GetMapping("/receitas/nova")
    public String nova(
            @RequestParam(required = false) Long idLivro,
            HttpSession session,
            Model model) {

        UsuarioDTO logado =
                (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        // Mantém os dados digitados quando o cadastro anterior deu erro
        if (!model.containsAttribute("receita")) {
            ReceitaDTO receita = new ReceitaDTO();
            receita.setTagIds(new ArrayList<>());
            model.addAttribute("receita", receita);
        }

        if (idLivro != null) {
            livroService.buscarPorId(idLivro)
                    .filter(livro -> livro.getIdDono().equals(logado.getIdUsuario()))
                    .ifPresent(livro -> model.addAttribute("livroDestino", livro));
        }

        model.addAttribute("usuario", logado);
        carregarDadosFormulario(model, logado.getIdUsuario());

        return "receitas/formulario";
    }

    @PostMapping("/receitas/salvar")
    public String salvar(
            @ModelAttribute ReceitaDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado =
                (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            dto.setIdAutor(logado.getIdUsuario());

            ReceitaDTO salva = receitaService.salvar(dto);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Receita cadastrada com sucesso! Agora adicione os ingredientes.");

            return "redirect:/receitas/" + salva.getIdReceita();

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro", e.getMessage());
            redirectAttributes.addFlashAttribute("receita", dto);

            return "redirect:/receitas/nova";
        }
    }

    @PostMapping("/receitas/salvar-no-livro/{idLivro}")
    public String salvarEmLivro(
            @PathVariable Long idLivro,
            @ModelAttribute ReceitaDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado =
                (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            Optional<LivroReceitaDTO> livroOpt =
                    livroService.buscarPorId(idLivro);

            if (livroOpt.isEmpty()) {
                throw new IllegalArgumentException("Livro não encontrado.");
            }

            LivroReceitaDTO livro = livroOpt.get();

            if (!livro.getIdDono().equals(logado.getIdUsuario())) {
                throw new IllegalArgumentException(
                        "Você não tem permissão para utilizar este livro.");
            }

            dto.setIdAutor(logado.getIdUsuario());

            receitaService.salvarEmLivro(dto, idLivro);

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Receita cadastrada e adicionada ao livro com sucesso!");

            return "redirect:/livros/" + idLivro;

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro", e.getMessage());
            redirectAttributes.addFlashAttribute("receita", dto);

            return "redirect:/receitas/nova?idLivro=" + idLivro;
        }
    }

    @GetMapping("/receitas/editar/{id}")
    public String editar(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado =
                (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        Optional<ReceitaDTO> receitaOpt =
                receitaService.buscarPorId(id);

        if (receitaOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "erro", "Receita não encontrada.");

            return "redirect:/receitas";
        }

        ReceitaDTO receita = receitaOpt.get();

        if (!receita.getIdAutor().equals(logado.getIdUsuario())) {
            redirectAttributes.addFlashAttribute(
                    "erro", "Você não tem permissão para editar esta receita.");

            return "redirect:/receitas";
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("receita", receita);
        carregarDadosFormulario(model, logado.getIdUsuario());

        return "receitas/formulario";
    }

    @PostMapping("/receitas/atualizar")
    public String atualizar(
            @ModelAttribute ReceitaDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado =
                (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            Optional<ReceitaDTO> receitaOpt =
                    receitaService.buscarPorId(dto.getIdReceita());

            if (receitaOpt.isEmpty()) {
                throw new IllegalArgumentException("Receita não encontrada.");
            }

            ReceitaDTO receitaExistente = receitaOpt.get();

            if (!receitaExistente.getIdAutor().equals(logado.getIdUsuario())) {
                throw new IllegalArgumentException(
                        "Você não tem permissão para editar esta receita.");
            }

            dto.setIdAutor(logado.getIdUsuario());

            receitaService.atualizar(dto);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Receita atualizada com sucesso!");

            return "redirect:/receitas/" + dto.getIdReceita();

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro", e.getMessage());

            return dto.getIdReceita() != null
                    ? "redirect:/receitas/editar/" + dto.getIdReceita()
                    : "redirect:/receitas";
        }
    }

    @PostMapping("/receitas/excluir/{id}")
    public String excluir(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado =
                (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            Optional<ReceitaDTO> receitaOpt =
                    receitaService.buscarPorId(id);

            if (receitaOpt.isEmpty()) {
                throw new IllegalArgumentException("Receita não encontrada.");
            }

            ReceitaDTO receita = receitaOpt.get();

            if (!receita.getIdAutor().equals(logado.getIdUsuario())) {
                throw new IllegalArgumentException(
                        "Você não tem permissão para excluir esta receita.");
            }

            int qtdLivros = 0;

            for (LivroReceitaDTO livro : livroService.listarPorDono(logado.getIdUsuario())) {
                if (livro.getReceitaIds().contains(id)) {
                    qtdLivros++;
                }
            }

            receitaService.excluir(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem",
                    qtdLivros > 0
                            ? "Receita excluída com sucesso! Ela foi removida de "
                                + qtdLivros + " livro(s)."
                            : "Receita excluída com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro", e.getMessage());
        }

        return "redirect:/receitas";
    }

    private void carregarDadosIngredientes(Model model, Long idReceita, Long idUsuario) {

        List<ReceitaIngredienteDTO> itens =
                receitaIngredienteService.listarPorReceita(idReceita);

        Map<Long, String> nomesCategoria = new HashMap<>();

        for (CategoriaIngredienteDTO categoria :
                categoriaService.listarVisiveisParaUsuario(idUsuario)) {
            nomesCategoria.put(categoria.getIdCategoria(), categoria.getNomeCategoria());
        }

        // Ingredientes disponíveis para o usuário, agrupados por categoria (para o select)
        Map<Long, String> nomesIngrediente = new HashMap<>();
        Map<String, List<IngredienteDTO>> ingredientesPorCategoria = new TreeMap<>();

        for (IngredienteDTO ingrediente : ingredienteService.listarVisiveisParaUsuario(idUsuario)) {

            nomesIngrediente.put(ingrediente.getIdIngrediente(), ingrediente.getNomeIngrediente());

            ingredientesPorCategoria
                    .computeIfAbsent(
                            nomesCategoria.getOrDefault(ingrediente.getIdCategoria(), "Outros"),
                            chave -> new ArrayList<>())
                    .add(ingrediente);
        }

        for (List<IngredienteDTO> lista : ingredientesPorCategoria.values()) {
            lista.sort((a, b) ->
                    a.getNomeIngrediente().compareToIgnoreCase(b.getNomeIngrediente()));
        }

        List<UnidadeMedidaDTO> unidades = unidadeService.listarVisiveisParaUsuario(idUsuario);
        Map<Long, String> siglasUnidade = new HashMap<>();
        Map<Long, String> nomesUnidade = new HashMap<>();

        for (UnidadeMedidaDTO unidade : unidades) {
            siglasUnidade.put(unidade.getIdUnidade(), unidade.getSiglaUnidade());
            nomesUnidade.put(unidade.getIdUnidade(), unidade.getNomeUnidade());
        }

        model.addAttribute("itensReceita", itens);
        model.addAttribute("nomesIngrediente", nomesIngrediente);
        model.addAttribute("ingredientesPorCategoria", ingredientesPorCategoria);
        model.addAttribute("unidades", unidades);
        model.addAttribute("siglasUnidade", siglasUnidade);
        model.addAttribute("nomesUnidade", nomesUnidade);
    }

    // A descrição guarda o resumo da receita seguido dos passos, um por linha,
    // no formato "1. texto do passo"
    private static final Pattern PADRAO_PASSO = Pattern.compile("^\\s*\\d+[.)]\\s+(.+)$");

    private void carregarModoPreparo(Model model, String descricao) {

        StringBuilder resumo = new StringBuilder();
        List<String> passos = new ArrayList<>();

        if (descricao != null) {
            for (String linha : descricao.split("\\r?\\n")) {

                Matcher matcher = PADRAO_PASSO.matcher(linha);

                if (matcher.matches()) {
                    passos.add(matcher.group(1).trim());
                } else {
                    resumo.append(linha).append("\n");
                }
            }
        }

        model.addAttribute("resumoReceita", resumo.toString().strip());
        model.addAttribute("passosPreparo", passos);
    }

    private void carregarDadosFormulario(Model model, Long idUsuario) {

        model.addAttribute("tiposPrato", tipoPratoService.listarVisiveisParaUsuario(idUsuario));
        model.addAttribute("tags", tagService.listarVisiveisParaUsuario(idUsuario));
    }

    private Map<Long, String> mapearTiposPrato(List<TipoPratoDTO> tiposPrato) {

        Map<Long, String> nomes = new HashMap<>();

        for (TipoPratoDTO tipo : tiposPrato) {
            nomes.put(tipo.getIdTipoPrato(), tipo.getNomeTipoPrato());
        }

        return nomes;
    }

    private Map<Long, String> mapearTags(List<TagDTO> tags) {

        Map<Long, String> nomes = new HashMap<>();

        for (TagDTO tag : tags) {
            nomes.put(tag.getIdTag(), tag.getNomeTag());
        }

        return nomes;
    }

    private Map<Long, List<String>> mapearLivrosPorReceita(Long idUsuario) {

        Map<Long, List<String>> livrosPorReceita = new HashMap<>();

        for (LivroReceitaDTO livro : livroService.listarPorDono(idUsuario)) {
            for (Long idReceita : livro.getReceitaIds()) {
                livrosPorReceita
                        .computeIfAbsent(idReceita, chave -> new ArrayList<>())
                        .add(livro.getNomeLivro());
            }
        }

        return livrosPorReceita;
    }
}
