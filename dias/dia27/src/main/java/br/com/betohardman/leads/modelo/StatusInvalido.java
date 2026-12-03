package br.com.betohardman.leads.modelo;

// A segunda excecao sua. Repare no PACOTE: modelo, do lado do Cliente,
// e nao em servico junto da LeadNaoEncontrado.
//
// O motivo e simples: quem sabe quais status existem e o Cliente.
// A regra e dele, entao a excecao mora com ele.
//
// Compare com a LeadNaoEncontrado (pacote servico): ela e o corpo vazio,
// so o nome. Esta aqui LEVA UM DADO - o valor que o cliente tentou usar.
// Por isso ela tem construtor e a outra nao.

// TODO-1: duas coisas, nesta ordem.
//
//   a) a linha que declara a classe. Ela precisa HERDAR de RuntimeException,
//      senao ela e um objeto comum e o "throw" nao aceita.
//
//   b) dentro dela, o construtor. Recebe o valor recusado e repassa a
//      mensagem pronta pro pai, com super(...).
//      A mensagem tem que CONTER o valor - e isso que o teste confere.
    public class StatusInvalido extends RuntimeException {
        public StatusInvalido(String tentado) {
            super("status invalido: " + tentado);
        }
}

