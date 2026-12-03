package br.com.betohardman.leads.web;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import br.com.betohardman.leads.modelo.StatusInvalido;
import br.com.betohardman.leads.servico.LeadNaoEncontrado;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

    @RestControllerAdvice
public class TratadorDeErros {

        @ResponseStatus(HttpStatus.BAD_REQUEST)
        @ExceptionHandler(MethodArgumentNotValidException.class)

    public Map<String, String> tratarValidacao(MethodArgumentNotValidException e) {

        Map<String, String> erros = new HashMap<>();

        for (FieldError erro : e.getBindingResult().getFieldErrors()){
            erros.put(erro.getField(), erro.getDefaultMessage());
        }
    return erros;


    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(LeadNaoEncontrado.class)
    public Map<String, String> tratarNaoEncontrado(LeadNaoEncontrado e) {
        return Map.of("erro", "lead nao encontrado");
    }

    // NOVIDADE DO DIA 27: o terceiro tratador. Mesmo molde dos dois de cima,
    // com outros dois valores. A mensagem vem da propria excecao - e por isso
    // que ela carrega um dado.
    //
    // TODO-3: as DUAS anotacoes deste metodo.
    //   a) o codigo HTTP da resposta. Status invalido e culpa de quem pediu.
    //      Regua do dia 18: 4xx e culpa de quem pede, 5xx de quem responde.
    //   b) qual excecao este metodo atende.
   @ResponseStatus(HttpStatus.BAD_REQUEST)
   @ExceptionHandler(StatusInvalido.class)
    public Map<String, String> tratarStatusInvalido(StatusInvalido e) {
        return Map.of("erro", e.getMessage());
    }
}
