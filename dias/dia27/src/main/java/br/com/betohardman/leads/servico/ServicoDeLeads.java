package br.com.betohardman.leads.servico;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import br.com.betohardman.leads.modelo.Cliente;
import br.com.betohardman.leads.repositorio.Repositorio;

 @Service
public class ServicoDeLeads {

    // NOVIDADE DO DIA 27: o log de verdade.
    // Ele nasce de uma FABRICA, a LoggerFactory, que recebe a classe dona
    // dele - e por isso que o log sabe dizer de onde veio cada linha.
    //
    // static final porque e UM por classe, nao um por objeto: nao faz
    // sentido cada lead criado ganhar o seu proprio log.
    //
    // TODO-4: a linha que declara esse campo.
    private static final Logger log = LoggerFactory.getLogger(ServicoDeLeads.class);
    private final Repositorio repo;

    public ServicoDeLeads(Repositorio repo) {
        this.repo = repo;
    }

    public Map<String, Integer> resumo() {
        return repo.contarPorStatus();
    }

    public List<Cliente> listar(String status) {
        if (status == null) {
            return repo.listar();
        }
        return repo.porStatus(status);
    }

    public Cliente buscar(Long id) {
    Cliente c = repo.buscarPorId(id);
    if (c == null) {
        throw new LeadNaoEncontrado();
    }
        return c;
    }

    public void remover(Long id) {
    repo.remover(id);
    }

    public Cliente criar(String nome, String whatsapp) {
        Cliente c = new Cliente(nome, whatsapp);
        repo.salvar(c);
        log.info("lead criado: id={} nome={}", c.getId(), nome);
        // TODO-5: registre o lead criado no log, nivel INFO, com o id e o nome.
        //         Use {} no lugar dos valores, nao soma de String com +.
        //         O motivo esta no EXERCICIO.md, secao 4.
        return c;
    }

    public Cliente mudarStatus(Long id, String novoStatus) {
        Cliente c = buscar(id);
        c.mudarStatus(novoStatus);
        repo.salvar(c);
        return c;
        }

    }

