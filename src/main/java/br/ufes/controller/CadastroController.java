package br.ufes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.ufes.model.categoriaingrediente.ICategoriaIngredienteService;
import br.ufes.model.tag.ITagService;
import br.ufes.model.tipoprato.ITipoPratoService;
import br.ufes.model.unidademedida.IUnidadeMedidaService;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class CadastroController {

    private final ITagService tagService;
    private final ICategoriaIngredienteService categoriaService;
    private final ITipoPratoService tipoPratoService;
    private final IUnidadeMedidaService unidadeService;

    public CadastroController(
            ITagService tagService,
            ICategoriaIngredienteService categoriaService,
            ITipoPratoService tipoPratoService,
            IUnidadeMedidaService unidadeService) {

        this.tagService = tagService;
        this.categoriaService = categoriaService;
        this.tipoPratoService = tipoPratoService;
        this.unidadeService = unidadeService;
    }

    @GetMapping("/cadastros")
    public String index(HttpSession session, Model model) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", logado);
        model.addAttribute("qtdTags", tagService.listarVisiveisParaUsuario(logado.getIdUsuario()).size());
        model.addAttribute("qtdCategorias", categoriaService.listarVisiveisParaUsuario(logado.getIdUsuario()).size());
        model.addAttribute("qtdTiposPrato", tipoPratoService.listarVisiveisParaUsuario(logado.getIdUsuario()).size());
        model.addAttribute("qtdUnidades", unidadeService.listarVisiveisParaUsuario(logado.getIdUsuario()).size());

        return "cadastros/index";
    }
}
