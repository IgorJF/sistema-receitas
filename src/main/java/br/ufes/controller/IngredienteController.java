package br.ufes.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class IngredienteController {

    private final IIngredienteService ingredienteService;
    private final ICategoriaIngredienteService categoriaService;

    public IngredienteController(
            IIngredienteService ingredienteService,
            ICategoriaIngredienteService categoriaService) {

        this.ingredienteService = ingredienteService;
        this.categoriaService = categoriaService;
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

        ingredientes.sort((a, b) ->
                a.getNomeIngrediente().compareToIgnoreCase(b.getNomeIngrediente()));

        List<CategoriaIngredienteDTO> categorias = categoriaService.listarVisiveisParaUsuario(logado.getIdUsuario());

        Map<Long, String> nomesCategoria = new HashMap<>();

        for (CategoriaIngredienteDTO categoria : categorias) {
            nomesCategoria.put(categoria.getIdCategoria(), categoria.getNomeCategoria());
        }

        // Quantidade de receitas que usam cada ingrediente do usuário (para os avisos de exclusão)
        Map<Long, Long> usoEmReceitas = new HashMap<>();
        int qtdMeus = 0;

        for (IngredienteDTO ingrediente : ingredientes) {

            usoEmReceitas.put(
                    ingrediente.getIdIngrediente(),
                    ingredienteService.contarUsoEmReceitas(
                            ingrediente.getIdIngrediente(),
                            logado.getIdUsuario()));

            if (logado.getIdUsuario().equals(ingrediente.getIdDono())) {
                qtdMeus++;
            }
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("ingredientes", ingredientes);
        model.addAttribute("categorias", categorias);
        model.addAttribute("nomesCategoria", nomesCategoria);
        model.addAttribute("usoEmReceitas", usoEmReceitas);
        model.addAttribute("qtdMeus", qtdMeus);
        model.addAttribute("qtdSistema", ingredientes.size() - qtdMeus);
        model.addAttribute("idCategoriaSelecionada", idCategoria);

        return "ingredientes/lista";
    }

    @GetMapping("/ingredientes/novo")
    public String novo(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", logado);

        // Mantém os dados digitados quando o cadastro anterior deu erro
        if (!model.containsAttribute("ingrediente")) {
            model.addAttribute("ingrediente", new IngredienteDTO());
        }

        model.addAttribute("categorias", categoriaService.listarVisiveisParaUsuario(logado.getIdUsuario()));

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
            redirectAttributes.addFlashAttribute("ingrediente", dto);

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

                    if (!model.containsAttribute("ingrediente")) {
                        model.addAttribute("ingrediente", ingrediente);
                    }

                    model.addAttribute("categorias", categoriaService.listarVisiveisParaUsuario(logado.getIdUsuario()));
                    return "ingredientes/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "erro", "Ingrediente não encontrado ou é um ingrediente padrão do sistema.");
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

            if (dto.getIdIngrediente() == null) {
                return "redirect:/ingredientes";
            }

            redirectAttributes.addFlashAttribute("ingrediente", dto);

            return "redirect:/ingredientes/editar/" + dto.getIdIngrediente();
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
