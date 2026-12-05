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

import br.ufes.model.unidademedida.IUnidadeMedidaService;
import br.ufes.model.unidademedida.UnidadeMedidaDTO;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class UnidadeMedidaController {

    private final IUnidadeMedidaService unidadeService;

    public UnidadeMedidaController(IUnidadeMedidaService unidadeService) {
        this.unidadeService = unidadeService;
    }

    @GetMapping("/unidades")
    public String listar(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        List<UnidadeMedidaDTO> unidades = unidadeService.listarVisiveisParaUsuario(logado.getIdUsuario());

        // Quantidade de ingredientes de receitas que usam cada unidade (para os avisos de exclusão)
        Map<Long, Long> qtdUso = new HashMap<>();

        for (UnidadeMedidaDTO unidade : unidades) {
            qtdUso.put(
                    unidade.getIdUnidade(),
                    unidadeService.contarUso(unidade.getIdUnidade(), logado.getIdUsuario()));
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("unidades", unidades);
        model.addAttribute("qtdUso", qtdUso);

        return "unidades/lista";
    }

    @PostMapping("/unidades/salvar")
    public String salvar(
            @ModelAttribute("unidade") UnidadeMedidaDTO dto,
            @RequestParam(required = false) String voltar,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            unidadeService.salvar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Unidade de medida cadastrada com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("unidadeComErro", dto);
        }

        return "redirect:" + destino(voltar, "/unidades");
    }

    @PostMapping("/unidades/atualizar")
    public String atualizar(
            @ModelAttribute("unidade") UnidadeMedidaDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            unidadeService.atualizar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Unidade de medida atualizada com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("unidadeComErro", dto);
        }

        return "redirect:/unidades";
    }

    @PostMapping("/unidades/excluir/{id}")
    public String excluir(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            unidadeService.excluir(id, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Unidade de medida excluída com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/unidades";
    }

    // Volta para a tela de origem (ex.: cadastro rápido feito no formulário de receita)
    private String destino(String voltar, String padrao) {

        if (voltar != null && voltar.startsWith("/") && !voltar.startsWith("//")) {
            return voltar;
        }

        return padrao;
    }
}
