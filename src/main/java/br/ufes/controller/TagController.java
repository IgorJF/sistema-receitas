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

import br.ufes.model.tag.ITagService;
import br.ufes.model.tag.TagDTO;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class TagController {

    private final ITagService tagService;

    public TagController(ITagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/tags")
    public String listar(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        List<TagDTO> tags = tagService.listarVisiveisParaUsuario(logado.getIdUsuario());

        // Quantidade de receitas que usam cada tag (para os avisos de exclusão)
        Map<Long, Long> usoEmReceitas = new HashMap<>();

        for (TagDTO tag : tags) {
            usoEmReceitas.put(tag.getIdTag(), tagService.contarReceitas(tag.getIdTag(), logado.getIdUsuario()));
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("tags", tags);
        model.addAttribute("usoEmReceitas", usoEmReceitas);

        return "tags/lista";
    }

    @PostMapping("/tags/salvar")
    public String salvar(
            @ModelAttribute("tag") TagDTO dto,
            @RequestParam(required = false) String voltar,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            tagService.salvar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Tag cadastrada com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("tagComErro", dto);
        }

        return "redirect:" + destino(voltar, "/tags");
    }

    @PostMapping("/tags/atualizar")
    public String atualizar(
            @ModelAttribute("tag") TagDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            tagService.atualizar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Tag atualizada com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("tagComErro", dto);
        }

        return "redirect:/tags";
    }

    @PostMapping("/tags/excluir/{id}")
    public String excluir(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            long qtdReceitas = tagService.contarReceitas(id, logado.getIdUsuario());

            tagService.excluir(id, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso",
                    qtdReceitas > 0
                            ? "Tag excluída com sucesso! Ela foi removida de "
                                + qtdReceitas + " receita(s)."
                            : "Tag excluída com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/tags";
    }

    // Volta para a tela de origem (ex.: cadastro rápido feito no formulário de receita)
    private String destino(String voltar, String padrao) {

        if (voltar != null && voltar.startsWith("/") && !voltar.startsWith("//")) {
            return voltar;
        }

        return padrao;
    }
}
