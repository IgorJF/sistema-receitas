package br.ufes.controller;

import java.io.IOException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufes.model.usuario.IUsuarioService;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class ContaController {

    private final IUsuarioService usuarioService;

    public ContaController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/conta")
    public String minhaConta(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", logado);

        return "conta/index";
    }

    @PostMapping("/conta/foto/url")
    public String fotoPorUrl(
            @RequestParam(required = false) String urlAvatar,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            UsuarioDTO atualizado = usuarioService.atualizarFotoPorUrl(logado.getIdUsuario(), urlAvatar);

            session.setAttribute("usuarioLogado", atualizado);

            redirectAttributes.addFlashAttribute("sucesso", "Foto de perfil atualizada com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            redirectAttributes.addFlashAttribute("urlDigitada", urlAvatar);
        }

        return "redirect:/conta";
    }

    @PostMapping("/conta/foto/arquivo")
    public String fotoPorArquivo(
            @RequestParam(required = false) MultipartFile arquivo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            if (arquivo == null || arquivo.isEmpty()) {
                throw new IllegalArgumentException("Selecione uma imagem do computador.");
            }

            UsuarioDTO atualizado = usuarioService.atualizarFotoPorArquivo(
                    logado.getIdUsuario(), arquivo.getOriginalFilename(), arquivo.getBytes());

            session.setAttribute("usuarioLogado", atualizado);

            redirectAttributes.addFlashAttribute("sucesso", "Foto de perfil atualizada com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());

        } catch (IOException e) {

            redirectAttributes.addFlashAttribute("erro", "Não foi possível ler a imagem enviada.");
        }

        return "redirect:/conta";
    }

    @PostMapping("/conta/foto/remover")
    public String removerFoto(HttpSession session, RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            UsuarioDTO atualizado = usuarioService.removerFoto(logado.getIdUsuario());

            session.setAttribute("usuarioLogado", atualizado);

            redirectAttributes.addFlashAttribute(
                    "sucesso", "Foto removida. Agora aparece a inicial do seu nome.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/conta";
    }
}
