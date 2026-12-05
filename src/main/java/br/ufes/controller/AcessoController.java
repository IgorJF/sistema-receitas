package br.ufes.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.ufes.model.ingrediente.IIngredienteService;
import br.ufes.model.livroreceita.ILivroReceitaService;
import br.ufes.model.receita.IReceitaService;
import br.ufes.model.usuario.IUsuarioService;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class AcessoController {

    private final IUsuarioService usuarioService;
    private final ILivroReceitaService livroService;
    private final IReceitaService receitaService;
    private final IIngredienteService ingredienteService;

    public AcessoController(
            IUsuarioService usuarioService,
            ILivroReceitaService livroService,
            IReceitaService receitaService,
            IIngredienteService ingredienteService) {
        this.usuarioService = usuarioService;
        this.livroService = livroService;
        this.receitaService = receitaService;
        this.ingredienteService = ingredienteService;
    }

    @GetMapping("/")
    public String raiz(HttpSession session) {
        return session.getAttribute("usuarioLogado") != null ? "redirect:/home" : "redirect:/login";
    }

    @GetMapping("/login")
    public String telaLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String processarLogin(@RequestParam String emailUsuario,
                                 @RequestParam String senhaUsuario,
                                 HttpSession session,
                                 Model model) {
        Optional<UsuarioDTO> usuario = usuarioService.autenticar(emailUsuario, senhaUsuario);
        if (usuario.isPresent()) {
            session.setAttribute("usuarioLogado", usuario.get());
            return "redirect:/home";
        }
        model.addAttribute("erro", "E-mail ou senha inválidos.");
        model.addAttribute("emailDigitado", emailUsuario);
        return "login";
    }

    @GetMapping("/cadastro")
    public String telaCadastro(Model model) {
        model.addAttribute("usuario", new UsuarioDTO());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String processarCadastro(@ModelAttribute("usuario") UsuarioDTO dto, Model model) {
        try {
            usuarioService.cadastrar(dto);
            return "redirect:/login?cadastrado";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            return "cadastro";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");
        if (logado == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", logado);
        model.addAttribute("livros", livroService.listarPorDono(logado.getIdUsuario()));
        model.addAttribute("receitas", receitaService.listarPorAutor(logado.getIdUsuario()));
        model.addAttribute(
                "ingredientes",
                ingredienteService.listarDoDono(logado.getIdUsuario()));
        return "home";
    }
}