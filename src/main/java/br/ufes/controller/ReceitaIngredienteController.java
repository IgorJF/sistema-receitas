package br.ufes.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufes.model.receita.IReceitaService;
import br.ufes.model.receita.ReceitaDTO;
import br.ufes.model.receitaingrediente.IReceitaIngredienteService;
import br.ufes.model.receitaingrediente.ReceitaIngredienteDTO;
import br.ufes.model.usuario.UsuarioDTO;
import jakarta.servlet.http.HttpSession;

@Controller
public class ReceitaIngredienteController {

    private final IReceitaIngredienteService receitaIngredienteService;
    private final IReceitaService receitaService;

    public ReceitaIngredienteController(
            IReceitaIngredienteService receitaIngredienteService,
            IReceitaService receitaService) {

        this.receitaIngredienteService = receitaIngredienteService;
        this.receitaService = receitaService;
    }

    @PostMapping("/receitas/{idReceita}/ingredientes/adicionar")
    public String adicionar(
            @PathVariable Long idReceita,
            @ModelAttribute ReceitaIngredienteDTO dto,
            BindingResult bindingResult,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            verificarQuantidade(bindingResult);
            receitaDoUsuario(idReceita, logado);

            dto.setIdReceita(idReceita);

            receitaIngredienteService.salvar(dto);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Ingrediente adicionado à receita com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/receitas/" + idReceita;
    }

    @PostMapping("/receitas/{idReceita}/ingredientes/atualizar")
    public String atualizar(
            @PathVariable Long idReceita,
            @ModelAttribute ReceitaIngredienteDTO dto,
            BindingResult bindingResult,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            verificarQuantidade(bindingResult);
            receitaDoUsuario(idReceita, logado);
            itemDaReceita(dto.getIdReceitaIngrediente(), idReceita);

            receitaIngredienteService.atualizar(dto);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Ingrediente da receita atualizado com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/receitas/" + idReceita;
    }

    @PostMapping("/receitas/{idReceita}/ingredientes/remover/{idItem}")
    public String remover(
            @PathVariable Long idReceita,
            @PathVariable Long idItem,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        UsuarioDTO logado = (UsuarioDTO) session.getAttribute("usuarioLogado");

        if (logado == null) {
            return "redirect:/login";
        }

        try {
            receitaDoUsuario(idReceita, logado);
            itemDaReceita(idItem, idReceita);

            receitaIngredienteService.excluir(idItem);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Ingrediente removido da receita com sucesso!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/receitas/" + idReceita;
    }

    private void verificarQuantidade(BindingResult bindingResult) {

        if (bindingResult.hasFieldErrors("quantidade")) {
            throw new IllegalArgumentException("Informe uma quantidade válida.");
        }

        if (bindingResult.hasErrors()) {
            throw new IllegalArgumentException("Dados do ingrediente inválidos.");
        }
    }

    private ReceitaDTO receitaDoUsuario(Long idReceita, UsuarioDTO logado) {

        Optional<ReceitaDTO> receitaOpt = receitaService.buscarPorId(idReceita);

        if (receitaOpt.isEmpty()) {
            throw new IllegalArgumentException("Receita não encontrada.");
        }

        if (!receitaOpt.get().getIdAutor().equals(logado.getIdUsuario())) {
            throw new IllegalArgumentException(
                    "Você não tem permissão para alterar esta receita.");
        }

        return receitaOpt.get();
    }

    private void itemDaReceita(Long idItem, Long idReceita) {

        if (idItem == null) {
            throw new IllegalArgumentException("Ingrediente da receita não informado.");
        }

        ReceitaIngredienteDTO item = receitaIngredienteService.buscarPorId(idItem)
                .orElseThrow(() ->
                    new IllegalArgumentException("Ingrediente da receita não encontrado."));

        if (!item.getIdReceita().equals(idReceita)) {
            throw new IllegalArgumentException(
                    "Este ingrediente não pertence a esta receita.");
        }
    }
}
