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

import br.ufes.model.tipoprato.ITipoPratoService;
import br.ufes.model.tipoprato.TipoPratoDTO;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class TipoPratoController {

    private final ITipoPratoService tipoPratoService;

    public TipoPratoController(ITipoPratoService tipoPratoService) {
        this.tipoPratoService = tipoPratoService;
    }

    @GetMapping("/tipos-prato")
    public String listar(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        List<TipoPratoDTO> tiposPrato = tipoPratoService.listarVisiveisParaUsuario(logado.getIdUsuario());

        // Quantidade de receitas de cada tipo de prato (para os avisos de exclusão)
        Map<Long, Long> qtdReceitas = new HashMap<>();

        for (TipoPratoDTO tipo : tiposPrato) {
            qtdReceitas.put(
                    tipo.getIdTipoPrato(),
                    tipoPratoService.contarReceitas(tipo.getIdTipoPrato(), logado.getIdUsuario()));
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("tiposPrato", tiposPrato);
        model.addAttribute("qtdReceitas", qtdReceitas);

        return "tipos-prato/lista";
    }

    @PostMapping("/tipos-prato/salvar")
    public String salvar(
            @ModelAttribute("tipoPrato") TipoPratoDTO dto,
            @RequestParam(required = false) String voltar,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            tipoPratoService.salvar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Tipo de prato cadastrado com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoPratoComErro", dto);
        }

        return "redirect:" + destino(voltar, "/tipos-prato");
    }

    @PostMapping("/tipos-prato/atualizar")
    public String atualizar(
            @ModelAttribute("tipoPrato") TipoPratoDTO dto,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            tipoPratoService.atualizar(dto, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Tipo de prato atualizado com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("tipoPratoComErro", dto);
        }

        return "redirect:/tipos-prato";
    }

    @PostMapping("/tipos-prato/excluir/{id}")
    public String excluir(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            tipoPratoService.excluir(id, logado.getIdUsuario());

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Tipo de prato excluído com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/tipos-prato";
    }

    // Volta para a tela de origem (ex.: cadastro rápido feito no formulário de receita)
    private String destino(String voltar, String padrao) {

        if (voltar != null && voltar.startsWith("/") && !voltar.startsWith("//")) {
            return voltar;
        }

        return padrao;
    }
}
