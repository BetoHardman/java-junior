# Dia 26 — configuracao por fora e o jar que roda sozinho

Vinte e cinco dias construindo, e a aplicacao so roda de um jeito: aqui, nesta
maquina, com o IntelliJ aberto ou o Maven na mao.

Hoje ela vira um **arquivo so** que roda em qualquer lugar que tenha Java — e que
muda de comportamento **sem recompilar**.

Isso nao e "quase deploy". Isso **e** deploy. O resto e escolher onde hospedar.

---

## 1. O problema que o dia resolve

Pensa no que acontece quando esta API sair daqui:

- Na sua maquina o banco e um arquivo em `./dados/`
- No servidor vai ser outro caminho, ou outro banco
- Aqui a porta e 8080
- La pode ser qualquer uma, decidida pelo hospedeiro

Se esses valores estiverem **escritos no codigo**, voce precisa recompilar pra
cada lugar. E ai existem duas versoes do mesmo programa, e um dia elas divergem.

A regra da industria e uma so: **o codigo e igual em todo lugar; o que muda e a
configuracao de fora.**

---

## 2. Configuracao sua, com nome seu

O `application.properties` ja tinha linhas do Spring:

```properties
spring.datasource.url=jdbc:h2:file:./dados/leads
```

Hoje entram duas que **nao sao do Spring** — sao suas:

```properties
leads.ambiente=desenvolvimento
leads.versao=1.0.0
```

O prefixo `leads.` voce inventou. E assim mesmo que se faz: o Spring usa
`spring.`, cada biblioteca usa o seu, e o seu projeto usa o dele. Isso evita que
um dia um nome seu colida com um nome deles.

### Lendo o valor no codigo

```java
@Value("${leads.ambiente}")
private String ambiente;
```

Le-se: *"Spring, procura a chave `leads.ambiente` e poe o valor aqui dentro"*.

> **Cuidado:** se a chave nao existir, a aplicacao **nao sobe**. Ela estoura no
> arranque dizendo que nao achou. Isso parece grosseiro, mas e proposital: e
> melhor falhar na hora de ligar do que rodar meio mes com uma configuracao
> faltando e descobrir no pior dia.

---

## 3. A prova: o teste usa OUTRO valor

Abra os dois arquivos lado a lado.

`src/main/resources/application.properties`:
```properties
leads.ambiente=desenvolvimento
```

`src/test/resources/application.properties` (ja vem pronto):
```properties
leads.ambiente=teste
```

O teste de hoje exige que `/info` responda **`teste`**. Nenhuma linha de codigo
Java muda entre um caso e outro — **so o arquivo de configuracao.**

Isso e o dia inteiro em uma frase.

---

## 4. O jar que roda sozinho

Rode isto antes de mexer no `pom.xml`:

```bash
cd dias/dia26
mvn package -DskipTests
```

Olhe o tamanho do que saiu em `target/`:

```
dia26-1.0-SNAPSHOT.jar      18 KB
```

**18 KB.** So o seu codigo, sem nada em volta. Tente rodar e nao vai: faltam o
Spring, o Tomcat, o H2, o Hibernate — tudo que o Maven buscava pra voce.

O TODO-4 conserta isso. Com o plugin no lugar, o mesmo comando produz:

```
dia26-1.0-SNAPSHOT.jar      54,8 MB
```

**De 18 KB pra 54,8 MB.** A diferenca sao as bibliotecas, empacotadas junto, mais
um servidor web embutido. E um arquivo que **nao precisa de Maven, nem de IDE,
nem de Tomcat instalado.** So de Java.

O plugin chama-se `spring-boot-maven-plugin`, do grupo
`org.springframework.boot`. Nao precisa de versao — o `spring-boot-starter-parent`
la em cima do `pom.xml` ja decide qual.

### Rodando

```bash
java -jar target/dia26-1.0-SNAPSHOT.jar
```

---

## 5. O que voce escreve hoje

| TODO | Onde | O que e |
|---|---|---|
| 1 | `src/main/resources/application.properties` | as duas chaves `leads.*` |
| 2 | `web/ControladorInfo.java` | as duas anotacoes `@Value` |
| 3 | `web/ControladorInfo.java` | a anotacao do endereco `/info` |
| 4 | `pom.xml` | o bloco `<build>` com o plugin |

### Antes de escrever, roda

```bash
jt teste dia26
```

```
Tests run: 9, Failures: 1, Errors: 0, Skipped: 0
expected: <200> but was: <404>
```

Oito passando — os do dia 24 e do dia 25, que continuam valendo. Um vermelho: o
`/info` ainda nao existe, entao responde 404.

---

## 6. Fechar o dia

```bash
jt teste dia26
```

Alvo:

```
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
```

Passou? `jt ok "dia26 configuracao externa e jar executavel"`.

---

## 7. O experimento: a mesma aplicacao, outro ambiente

Depois dos quatro TODOs:

```bash
cd dias/dia26
mvn package -DskipTests
java -jar target/dia26-1.0-SNAPSHOT.jar --server.port=8099 --leads.ambiente=producao
```

Noutra janela:

```bash
curl http://localhost:8099/info
```

Saida real, eu rodei:

```json
{"ambiente":"producao","versao":"1.0.0"}
```

Repare no que aconteceu. O `application.properties` continua dizendo
`desenvolvimento`. O jar e **o mesmo byte por byte**. E ele respondeu
`producao`, na porta 8099 em vez da 8080.

**Argumento de linha de comando ganha do arquivo.** Essa e a ordem de precedencia
do Spring, e e ela que torna deploy possivel: o hospedeiro passa a porta e as
credenciais por fora, e voce manda o mesmo jar pra todo lugar.

### Uma coisa que eu descobri rodando

Chamei `/info` e `/leads` logo que o jar subiu. O `/info` respondeu certo; o
`/leads` voltou `[]`.

Nao e defeito. A `Carteira` e um `CommandLineRunner`, e o Spring roda ele
**depois** de abrir a porta. Existe uma fresta de alguns milissegundos em que a
aplicacao ja responde e os dados ainda nao chegaram.

Em producao isso tem nome — *readiness* — e e por isso que servidor serio so
manda transito pra aplicacao depois que ela avisa que esta pronta, nao assim que
a porta abre.

Pra parar o jar: `Ctrl+C` na janela onde ele esta rodando.
