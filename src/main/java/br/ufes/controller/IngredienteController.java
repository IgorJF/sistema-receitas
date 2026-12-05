package br.ufes.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufes.model.ingrediente.IIngredienteService;
import br.ufes.model.ingrediente.IngredienteDTO;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class IngredienteController {

    private final IIngredienteService ingredienteService;

    public IngredienteController(IIngredienteService ingredienteService) {
        this.ingredienteService = ingredienteService;
    }

    @GetMapping("/ingredientes")
    public String listar(
            @RequestParam(required = false) Long idCategoria,
            HttpSession session,
            Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        List<IngredienteDTO> ingredientes = idCategoria == null
                ? ingredienteService.listarVisiveisParaUsuario(logado.getIdUsuario())
                : ingredienteService.listarVisiveisPorCategoria(
                        idCategoria, logado.getIdUsuario());

        model.addAttribute("usuario", logado);
        model.addAttribute("ingredientes", ingredientes);

        return "ingredientes/lista";
    }

    @GetMapping("/ingredientes/novo")
    public String novo(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("ingrediente", new IngredienteDTO());

        return "ingredientes/formulario";
    }

    @PostMapping("/ingredientes/salvar")
    public String salvar(
            @ModelAttribute("ingrediente") IngredienteDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            ingredienteService.salvar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Ingrediente cadastrado com sucesso!");

            return "redirect:/ingredientes";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());

            return "redirect:/ingredientes/novo";
        }
    }

    @GetMapping("/ingredientes/editar/{id}")
    public String editar(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        return ingredienteService.buscarDoDono(id, logado.getIdUsuario())
                .map(ingrediente -> {
                    model.addAttribute("usuario", logado);
                    model.addAttribute("ingrediente", ingrediente);
                    return "ingredientes/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "erro", "Ingrediente não encontrado.");
                    return "redirect:/ingredientes";
                });
    }

    @PostMapping("/ingredientes/atualizar")
    public String atualizar(
            @ModelAttribute("ingrediente") IngredienteDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            ingredienteService.atualizar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Ingrediente atualizado com sucesso!");

            return "redirect:/ingredientes";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());

            return "redirect:/ingredientes";
        }
    }

    @PostMapping("/ingredientes/excluir/{id}")
    public String excluir(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            ingredienteService.excluir(id, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Ingrediente excluído com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/ingredientes";
    }
}
