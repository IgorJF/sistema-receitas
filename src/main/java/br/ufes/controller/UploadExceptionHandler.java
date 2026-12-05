package br.ufes.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// O limite de tamanho do upload é verificado antes de chegar no controller,
// então o aviso para o usuário é tratado aqui
@ControllerAdvice
public class UploadExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String arquivoGrandeDemais(RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute("erro", "A imagem deve ter no máximo 2 MB.");

        return "redirect:/conta";
    }
}
