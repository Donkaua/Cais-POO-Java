package br.edu.recife.cais.service;

import br.edu.recife.cais.model.Demanda;
import br.edu.recife.cais.model.enums.StatusDemanda;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.TipoDemanda;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.repository.DemandaRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.interfaces.ServicoIA;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Estória 5 — Cadastro de demanda por empresa/governo,
 * com categorização por ODS (IA) aplicada.
 */
@Service
public class DemandaService {

    private final DemandaRepository demandaRepository;
    private final ServicoIA ia;
    private final AuthContext authContext;

    public DemandaService(DemandaRepository demandaRepository, ServicoIA ia,
                          AuthContext authContext) {
        this.demandaRepository = demandaRepository;
        this.ia = ia;
        this.authContext = authContext;
    }

    @Transactional
    public Demanda criar(TipoDemanda tipoDemanda, String titulo, String descricao,
                         String areaConhecimento, Set<String> tagsOds) {
        var usuario = authContext.atual();

        if (usuario.tipoConta() != TipoConta.EMPRESA && usuario.tipoConta() != TipoConta.GOVERNO) {
            throw new AcessoNegadoException(
                    "Apenas contas EMPRESA ou GOVERNO podem cadastrar demandas.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new RegraNegocioException("Titulo da demanda e obrigatorio.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new RegraNegocioException("Descricao da demanda e obrigatoria.");
        }

        Demanda demanda = new Demanda(usuario.id(), tipoDemanda, titulo, descricao, areaConhecimento);

        for (String ods : ia.sugerirTagsOds(descricao, areaConhecimento)) {
            demanda.adicionarOds(ods);
        }
        if (tagsOds != null) {
            tagsOds.forEach(demanda::adicionarOds);
        }
        return demandaRepository.save(demanda);
    }

    @Transactional
    public Demanda alterarStatus(Long idDemanda, StatusDemanda novoStatus) {
        Demanda demanda = buscar(idDemanda);
        if (!demanda.getIdUsuario().equals(authContext.idAtual())) {
            throw new AcessoNegadoException("Apenas o dono da demanda pode altera-la.");
        }
        demanda.setStatus(novoStatus);
        return demandaRepository.save(demanda);
    }

    @Transactional
    public Demanda bloquear(Long id) {
        return demandaRepository.bloquearPorId(id).orElseThrow(() -> new RecursoNaoEncontradoException("Demanda nao encontrada: " + id));
    }

    public Demanda buscar(Long id) {
        return demandaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Demanda nao encontrada: " + id));
    }

    public List<Demanda> porStatus(StatusDemanda status) {
        return demandaRepository.findByStatus(status == null ? StatusDemanda.ATIVA : status);
    }

    public List<Demanda> ativas() {
        return demandaRepository.findByStatus(StatusDemanda.ATIVA);
    }

    public List<Demanda> porUsuario(Long idUsuario) {
        return demandaRepository.findByIdUsuario(idUsuario);
    }

    // ---------- Consultas/regras para o controller ----------

    public boolean souDono(Demanda demanda) {
        return demanda.getIdUsuario().equals(authContext.idAtual());
    }

    public boolean tituloValido(String titulo) {
        return titulo != null && !titulo.isBlank();
    }

    public boolean descricaoValida(String descricao) {
        return descricao != null && !descricao.isBlank();
    }

    /** Persistência pura — regras de fluxo ficam no controller. */
    @Transactional
    public Demanda salvar(Demanda demanda) {
        return demandaRepository.save(demanda);
    }

    /** Aplica tags de ODS sugeridas pela IA simulada. */
    public void aplicarTagsIa(Demanda demanda, String descricao, String area) {
        for (String ods : ia.sugerirTagsOds(descricao, area)) {
            demanda.adicionarOds(ods);
        }
    }
}
