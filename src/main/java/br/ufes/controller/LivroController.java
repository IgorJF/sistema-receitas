
package br.ufes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufes.model.livroreceita.ILivroReceitaService;
import br.ufes.model.livroreceita.LivroReceitaDTO;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class LivroController {

    private final ILivroReceitaService livroService;

    public LivroController(ILivroReceitaService livroService) {
        this.livroService = livroService;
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

            livroService.excluir(id);

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Livro excluído com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/livros";
    }
}
