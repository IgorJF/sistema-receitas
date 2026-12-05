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
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class CategoriaIngredienteController {

    private final ICategoriaIngredienteService categoriaService;

    public CategoriaIngredienteController(ICategoriaIngredienteService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping("/categorias")
    public String listar(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        List<CategoriaIngredienteDTO> categorias = categoriaService.listarVisiveisParaUsuario(logado.getIdUsuario());

        // Quantidade de ingredientes em cada categoria (para os avisos de exclusão)
        Map<Long, Long> qtdIngredientes = new HashMap<>();

        for (CategoriaIngredienteDTO categoria : categorias) {
            qtdIngredientes.put(
                    categoria.getIdCategoria(),
                    categoriaService.contarIngredientes(categoria.getIdCategoria(), logado.getIdUsuario()));
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("categorias", categorias);
        model.addAttribute("qtdIngredientes", qtdIngredientes);

        return "categorias/lista";
    }

    @PostMapping("/categorias/salvar")
    public String salvar(
            @ModelAttribute("categoria") CategoriaIngredienteDTO dto,
            @RequestParam(required = false) String voltar,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            categoriaService.salvar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Categoria cadastrada com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("categoriaComErro", dto);
        }

        return "redirect:" + destino(voltar, "/categorias");
    }

    @PostMapping("/categorias/atualizar")
    public String atualizar(
            @ModelAttribute("categoria") CategoriaIngredienteDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            categoriaService.atualizar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Categoria atualizada com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("categoriaComErro", dto);
        }

        return "redirect:/categorias";
    }

    @PostMapping("/categorias/excluir/{id}")
    public String excluir(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            categoriaService.excluir(id, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Categoria excluída com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/categorias";
    }

    // Volta para a tela de origem (ex.: cadastro rápido feito no formulário de receita)
    private String destino(String voltar, String padrao) {

        if (voltar != null && voltar.startsWith("/") && !voltar.startsWith("//")) {
            return voltar;
        }

        return padrao;
    }
}
