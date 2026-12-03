# Dia 27 — o sistema para de mentir

Abra o `Cliente.java` e vá na linha do `mudarStatus`. Está lá desde o dia 15:

```java
} else {
    System.out.println("status invalido: " + novo);
}
```

Mande `PUT /leads/1` com `{"status":"derretido"}`. O que acontece:

| | |
|---|---|
| O status muda? | não |
| O servidor responde? | **200 OK** |
| Quem chamou acha que deu certo? | **sim** |
| Alguém vê a mensagem no console? | **não** |

Isso é pior que um erro. Um erro você conserta. **Isso é uma mentira** — o
sistema devolve 200, o cliente marca a tarefa como feita, e o lead fica
parado no status antigo para sempre.

Esse é o **erro mudo nº 7**, e hoje ele fecha.

---

## 1. Por que `System.out.println` morre em produção

No dia 1 ele era tudo que existia. Hoje ele é dívida. Três razões, em ordem
de gravidade:

**1. Ninguém está olhando.** Quando a API estiver num servidor, não existe
tela. O `println` escreve num lugar que nenhum ser humano abre.

**2. Ele não tem nível.** `println` é `println`. Não existe "isso é só
informação" e "isso é grave". Não dá para pedir "me mostre só os problemas".

**3. Ele não diz de onde veio.** Com cinquenta classes imprimindo, uma linha
solta no console é inútil: você não sabe quem escreveu nem quando.

O substituto resolve os três:

```
11:47:08.284 [main] INFO br.com.betohardman.leads.servico.ServicoDeLeads -- lead criado: id=1 nome=Luna Toys
     ^hora      ^quem    ^nivel  ^classe de origem                            ^a mensagem
```

Mesma linha de código, quatro informações a mais. E essa saída é **real** —
copiei do teste rodando aqui.

---

## 2. Como o log nasce

```java
private static final Logger log = LoggerFactory.getLogger(ServicoDeLeads.class);
```

Três coisas para entender nessa linha:

| Peça | Por quê |
|---|---|
| `LoggerFactory.getLogger(...)` | uma **fábrica**. Você não dá `new Logger` — quem monta é ela |
| `ServicoDeLeads.class` | é assim que o log sabe dizer de onde veio cada linha |
| `static final` | **um por classe**, não um por objeto |

O `static` tem motivo prático: criar lead não precisa criar log. Um só,
compartilhado, nasce quando a classe carrega e pronto.

> **Pegadinha:** em campo `static` não existe `this`. Então `getClass()`
> não funciona ali — tem que ser `ServicoDeLeads.class`.

### Os quatro níveis que importam

| Nível | Quando | Exemplo seu |
|---|---|---|
| `error` | quebrou, alguém precisa agir | banco fora do ar |
| `warn` | estranho, mas o sistema seguiu | status inválido recusado |
| `info` | aconteceu algo que o negócio quer saber | **lead criado** |
| `debug` | detalhe só para caçar bug | o JSON que chegou |

Nível é o que te deixa **desligar o barulho sem apagar o código**. Em
produção você sobe em `WARN`; quando um cliente reclama, você baixa para
`DEBUG` — sem recompilar, sem deploy. É o dia 26 valendo dinheiro.

---

## 3. O nível que cala você sem avisar

Linha 2 do seu `application.properties`:

```properties
logging.level.root=WARN
```

Você escreveu isso no dia 22 para o console parar de vomitar log do Spring.
Funcionou. Só que **você também está dentro do `root`.**

Então o seu `log.info` não vai aparecer. E repare no tipo de problema que
isso é: **não dá erro**. Compila, roda, passa. Simplesmente não sai nada.
É primo do erro mudo.

A correção é dizer o seu pacote especificamente — o mais específico ganha
do `root`.

---

## 4. `{}` em vez de `+`

```java
log.info("lead criado: id={} nome={}", c.getId(), nome);   // certo
log.info("lead criado: id=" + c.getId() + " nome=" + nome); // funciona, mas
```

Com `+`, o Java **monta a String antes** de chamar o `log.info` — ele não
tem escolha, o argumento tem que estar pronto. Se o nível estiver em `WARN`,
o log joga a String no lixo. Você pagou pelo trabalho e não usou nada.

Com `{}`, você entrega os pedaços. O log confere o nível primeiro e só
monta o texto se for imprimir.

Numa linha, ninguém sente. Num endpoint que roda 10 mil vezes por minuto,
dentro de um `for`, sente.

---

## 5. A exceção que leva um dado

Compare as duas:

```java
public class LeadNaoEncontrado extends RuntimeException {
}                                      // corpo vazio, so o nome

public class StatusInvalido extends RuntimeException {
    public StatusInvalido(String tentado) {
        super("status invalido: " + tentado);
    }
}
```

A diferença é o que a resposta consegue dizer. "lead nao encontrado" basta —
o id já estava na URL. Mas `{"erro":"status invalido"}` deixa o cliente no
escuro: **inválido por quê? qual valor ele deveria mandar?**

Então a exceção carrega o valor recusado, e o `super(...)` passa a mensagem
para o `RuntimeException`, que é quem guarda. Aí `e.getMessage()` devolve
ela pronta no tratador.

### E ela mora em `modelo`, não em `servico`

A `LeadNaoEncontrado` está em `servico`. Esta vai em `modelo`, do lado do
`Cliente`. O critério:

**quem conhece a regra é o dono da exceção.**

Quais status existem é conhecimento do `Cliente` — está escrito no `if` dele.
Então a exceção é dele. Isso não é frescura de organização: é o que mantém o
`modelo` sem depender do `servico`.

---

## 6. Os TODOs

Seis, e cinco deles são de **uma linha**.

| TODO | Arquivo | O que é |
|---|---|---|
| 1 | `modelo/StatusInvalido.java` | a classe e o construtor |
| 2 | `modelo/Cliente.java` | trocar o `println` pelo `throw` |
| 3 | `web/TratadorDeErros.java` | as duas anotações do terceiro tratador |
| 4 | `servico/ServicoDeLeads.java` | o campo do log |
| 5 | `servico/ServicoDeLeads.java` | a linha do `log.info` |
| 6 | `main/resources/application.properties` | o nível do seu pacote |

**Os imports já estão todos nos arquivos.** Não precisa mexer no topo de
nada hoje.

### Hoje o teste é o juiz, não o exercício

Nos dias 24 e 25 você escreveu os testes. Hoje eles **vêm prontos**, dois
novos, e o que você escreve é o código que eles julgam. Inverteu de
propósito: é assim que se trabalha quando a regra já está combinada.

### Antes de escrever, rode

```bash
jt teste dia27
```

```
[ERROR] TratadorDeErros.java:[8,39] cannot access br.com.betohardman.leads.modelo.StatusInvalido
[ERROR]   bad source file: ...\modelo\StatusInvalido.java
```

Leia a segunda linha com atenção: **"bad source file"**. O arquivo existe,
o Java abriu, e não encontrou classe nenhuma lá dentro. É exatamente o
TODO-1 — e é um erro novo no seu repertório.

---

## 7. O teste que mudou, e por que isso é certo

No dia 25 você escreveu este teste, e ele passava:

```java
void mudar_status_para_valor_invalido_mantem_o_status_anterior() {
    servico.mudarStatus(c.getId(), "cafe com leite");
    assertEquals("novo", servico.buscar(c.getId()).getStatus());
}
```

Ele passava porque o código imprimia e seguia. O teste estava certo sobre
o código — e o código estava errado sobre o negócio. **Um teste verde não
prova que a regra é boa. Prova que o código faz o que o teste diz.**

Hoje a promessa mudou: status inválido **reclama**. Então o teste muda com
ela, e virou `assertThrows`. Ele já está trocado no arquivo, com o motivo
escrito em cima.

Essa é a parte que ninguém te conta: teste não é prova de qualidade, é
**documentação executável da promessa atual**. Quando a promessa melhora,
o teste vermelho é a coisa certa acontecendo.

---

## 8. Fechar o dia

```bash
jt teste dia27
```

Alvo:

```
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
```

Passou? `jt ok "dia27 log de producao e o fim do erro mudo"`.

---

## 9. O experimento: veja o log aparecer e desaparecer

Sobe a aplicação:

```bash
jt rodar dia27
```

Noutro terminal:

```bash
curl -X POST http://localhost:8080/leads -H "Content-Type: application/json" -d "{\"nome\":\"Teste Log\",\"whatsapp\":\"61900001111\"}"
```

No terminal do servidor aparece a sua linha de log, com hora, nível e
classe de origem.

**Agora apague o TODO-6** do `application.properties` (a linha
`logging.level.br.com.betohardman`), reinicie e mande o mesmo `curl`.

O lead é criado. A resposta vem 200. **E o log não aparece.**

Você não mudou uma linha de Java. Mudou um arquivo de texto, e o sistema
ficou cego. É o mesmo poder do dia 26 — e é o mesmo risco: configuração
errada não dá erro, só muda o comportamento em silêncio.

Põe a linha de volta.

### E por que a Carteira continua com `println`?

Ela não virou log, de propósito. Olhe o que ela faz: desenha um painel para
**uma pessoa que está olhando o terminal naquele momento**.

| | `Carteira.imprimir()` | `ServicoDeLeads.criar()` |
|---|---|---|
| Para quem | humano, agora, na tela | operador, depois, procurando |
| O que é | relatório formatado | registro de um evento |
| Ferramenta | `System.out` | `Logger` |

Nem todo `println` é dívida. O da `Carteira` é saída de programa — é o
produto dele. O do `mudarStatus` era desculpa para não tratar erro.
