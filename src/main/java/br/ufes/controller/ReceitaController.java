package br.ufes.controller;

import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufes.model.livroreceita.ILivroReceitaService;
import br.ufes.model.livroreceita.LivroReceitaDTO;
import br.ufes.model.receita.IReceitaService;
import br.ufes.model.receita.ReceitaDTO;
import br.ufes.model.usuario.UsuarioDTO;

@Controller
public class ReceitaController {

    private final IReceitaService receitaService;
    private final ILivroReceitaService livroService;

    public ReceitaController(
            IReceitaService receitaService,
            ILivroReceitaService livroService) {

        this.receitaService = receitaService;
        this.livroService = livroService;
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

        model.addAttribute("usuario", logado);
        model.addAttribute("receitas", receitas);

        return "receitas/lista";
    }

    @GetMapping("/receitas/nova")
    public String nova(HttpSession session, Model model) {

        UsuarioDTO logado =
                (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("receita", new ReceitaDTO());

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

            receitaService.salvar(dto);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Receita cadastrada com sucesso!");

            return "redirect:/receitas";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro", e.getMessage());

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
                    "mensagem", "Receita adicionada ao livro com sucesso!");

            return "redirect:/livros";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro", e.getMessage());

            return "redirect:/livros";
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

            return "redirect:/receitas";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro", e.getMessage());

            return "redirect:/receitas";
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

            receitaService.excluir(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Receita excluída com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "erro", e.getMessage());
        }

        return "redirect:/receitas";
    }
}