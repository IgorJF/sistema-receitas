
package br.ufes.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufes.model.livroreceita.ILivroReceitaService;
import br.ufes.model.livroreceita.LivroReceitaDTO;
import br.ufes.model.receita.IReceitaService;
import br.ufes.model.receita.ReceitaDTO;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class LivroController {

    private final ILivroReceitaService livroService;
    private final IReceitaService receitaService;

    public LivroController(
            ILivroReceitaService livroService,
            IReceitaService receitaService) {

        this.livroService = livroService;
        this.receitaService = receitaService;
    }

    @GetMapping("/livros")
    public String listar(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("livros",
                livroService.listarPorDono(logado.getIdUsuario()));

        return "livros/lista";
    }

    @GetMapping("/livros/{id}")
    public String detalhar(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        return livroService.buscarPorId(id)
                .filter(livro -> livro.getIdDono().equals(logado.getIdUsuario()))
                .map(livro -> {

                    List<ReceitaDTO> receitasDoLivro = new ArrayList<>();
                    List<ReceitaDTO> receitasDisponiveis = new ArrayList<>();

                    for (ReceitaDTO receita :
                            receitaService.listarPorAutor(logado.getIdUsuario())) {

                        if (livro.getReceitaIds().contains(receita.getIdReceita())) {
                            receitasDoLivro.add(receita);
                        } else {
                            receitasDisponiveis.add(receita);
                        }
                    }

                    model.addAttribute("usuario", logado);
                    model.addAttribute("livro", livro);
                    model.addAttribute("receitasDoLivro", receitasDoLivro);
                    model.addAttribute("receitasDisponiveis", receitasDisponiveis);
                    return "livros/detalhe";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "erro", "Livro não encontrado.");
                    return "redirect:/livros";
                });
    }

    @GetMapping("/livros/novo")
    public String novo(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("livro", new LivroReceitaDTO());

        return "livros/formulario";
    }

    @PostMapping("/livros/salvar")
    public String salvar(
            @ModelAttribute("livro") LivroReceitaDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            dto.setIdDono(logado.getIdUsuario());

            livroService.salvar(dto);

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Livro cadastrado com sucesso!");

            return "redirect:/livros";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());

            return "redirect:/livros/novo";
        }
    }

    @GetMapping("/livros/editar/{id}")
    public String editar(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        return livroService.buscarPorId(id)
                .filter(livro -> livro.getIdDono().equals(logado.getIdUsuario()))
                .map(livro -> {
                    model.addAttribute("usuario", logado);
                    model.addAttribute("livro", livro);
                    return "livros/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "erro", "Livro não encontrado.");
                    return "redirect:/livros";
                });
    }

    @PostMapping("/livros/atualizar")
    public String atualizar(
            @ModelAttribute("livro") LivroReceitaDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {

            LivroReceitaDTO existente = livroService.buscarPorId(dto.getIdLivro())
                    .orElseThrow(() ->
                        new IllegalArgumentException("Livro não encontrado."));

            if (!existente.getIdDono().equals(logado.getIdUsuario())) {
                throw new IllegalArgumentException("Você não pode editar este livro.");
            }

            dto.setIdDono(logado.getIdUsuario());

            livroService.atualizar(dto);

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Livro atualizado com sucesso!");

            return "redirect:/livros";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());

            return "redirect:/livros";
        }
    }

    @PostMapping("/livros/excluir/{id}")
    public String excluir(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {

            LivroReceitaDTO livro = livroService.buscarPorId(id)
                    .orElseThrow(() ->
                        new IllegalArgumentException("Livro não encontrado."));

            if (!livro.getIdDono().equals(logado.getIdUsuario())) {
                throw new IllegalArgumentException("Você não pode excluir este livro.");
            }

            int qtdReceitas = livro.getReceitaIds().size();

            livroService.excluir(id);

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    qtdReceitas > 0
                            ? "Livro excluído com sucesso! " + qtdReceitas
                                + " receita(s) foram desvinculadas, mas continuam cadastradas."
                            : "Livro excluído com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/livros";
    }

    @PostMapping("/livros/{idLivro}/receitas/adicionar")
    public String adicionarReceita(
            @PathVariable Long idLivro,
            @RequestParam(required = false) Long idReceita,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {

            if (idReceita == null) {
                throw new IllegalArgumentException("Selecione uma receita.");
            }

            LivroReceitaDTO livro = livroService.buscarPorId(idLivro)
                    .orElseThrow(() ->
                        new IllegalArgumentException("Livro não encontrado."));

            if (!livro.getIdDono().equals(logado.getIdUsuario())) {
                throw new IllegalArgumentException("Você não pode alterar este livro.");
            }

            ReceitaDTO receita = receitaService.buscarPorId(idReceita)
                    .orElseThrow(() ->
                        new IllegalArgumentException("Receita não encontrada."));

            if (!receita.getIdAutor().equals(logado.getIdUsuario())) {
                throw new IllegalArgumentException(
                        "Você não pode adicionar esta receita ao livro.");
            }

            livroService.adicionarReceita(idLivro, idReceita);

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Receita adicionada ao livro com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/livros/" + idLivro;
    }

    @PostMapping("/livros/{idLivro}/receitas/remover/{idReceita}")
    public String removerReceita(
            @PathVariable Long idLivro,
            @PathVariable Long idReceita,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {

            LivroReceitaDTO livro = livroService.buscarPorId(idLivro)
                    .orElseThrow(() ->
                        new IllegalArgumentException("Livro não encontrado."));

            if (!livro.getIdDono().equals(logado.getIdUsuario())) {
                throw new IllegalArgumentException("Você não pode alterar este livro.");
            }

            livroService.removerReceita(idLivro, idReceita);

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Receita removida do livro com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/livros/" + idLivro;
    }
}
