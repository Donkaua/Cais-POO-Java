package br.edu.recife.cais.service;

import br.edu.recife.cais.model.Contato;
import br.edu.recife.cais.model.Match;
import br.edu.recife.cais.model.Nda;
import br.edu.recife.cais.model.Projeto;
import br.edu.recife.cais.model.enums.StatusNda;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.repository.ContatoRepository;
import br.edu.recife.cais.repository.NdaRepository;
import br.edu.recife.cais.repository.PerfilPesquisadorRepository;
import br.edu.recife.cais.security.AuthContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Estória 7 — Contato direto com proteção de propriedade intelectual (NDA).
 * Conteúdo técnico sensível só é liberado após assinatura do NDA.
 */
@Service
public class ContatoService {

    private final ContatoRepository contatoRepository;
    private final NdaRepository ndaRepository;
    private final ProjetoService projetoService;
    private final PerfilPesquisadorRepository perfilRepository;
    private final AuthContext authContext;
    private final MatchingService matchingService;
    private final br.edu.recife.cais.repository.UsuarioRepository usuarioRepository;

    public ContatoService(ContatoRepository contatoRepository, NdaRepository ndaRepository,
                          ProjetoService projetoService,
                          PerfilPesquisadorRepository perfilRepository, AuthContext authContext, MatchingService matchingService,
                          br.edu.recife.cais.repository.UsuarioRepository usuarioRepository) {
        this.contatoRepository = contatoRepository;
        this.ndaRepository = ndaRepository;
        this.projetoService = projetoService;
        this.perfilRepository = perfilRepository;
        this.authContext = authContext;
        this.matchingService = matchingService;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Contato solicitar(Long idDestino, Long idMatch, boolean exigeNda) {
        Long idOrigem = authContext.idAtual();
        if (idDestino == null) {
            throw new RegraNegocioException("Informe o usuario de destino do contato.");
        }
        if (idOrigem.equals(idDestino)) {
            throw new RegraNegocioException("Nao e possivel contatar a si mesmo.");
        }
        if (!usuarioRepository.existsById(idDestino)) throw new RecursoNaoEncontradoException("Destino inexistente.");
        if (idMatch != null) {
            var match = matchingService.buscar(idMatch);
            Long a = matchingService.donoDemanda(match), b = matchingService.donoCandidato(match);
            if (!((a.equals(idOrigem) && b.equals(idDestino)) || (b.equals(idOrigem) && a.equals(idDestino))))
                throw new AcessoNegadoException("Contato deve envolver as partes do match.");
            if (match.getIdProjeto() != null) exigeNda = true;
        }
        Contato contato = new Contato(idOrigem, idDestino, idMatch);
        if (exigeNda) {
            contato.setStatusNda(StatusNda.PENDENTE);
            contato.setStatusContato(br.edu.recife.cais.model.enums.StatusContato.BLOQUEADO);
            Contato salvo = contatoRepository.save(contato);
            ndaRepository.save(new Nda(salvo.getId()));
            return salvo;
        }
        return contatoRepository.save(contato);
    }

    @Transactional
    public Nda assinar(Long idContato) {
        Contato contato = buscar(idContato);
        if (!contato.getIdOrigem().equals(authContext.idAtual())
                && !contato.getIdDestino().equals(authContext.idAtual())) {
            throw new AcessoNegadoException("Apenas as partes do contato podem assinar o NDA.");
        }
        Nda nda = ndaRepository.bloquearPorContato(idContato)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "NDA nao encontrado para este contato."));
        nda.assinar(contato.getIdOrigem().equals(authContext.idAtual()));
        if (nda.getStatus() == StatusNda.ASSINADO) {
            contato.setStatusNda(StatusNda.ASSINADO);
            contato.setStatusContato(br.edu.recife.cais.model.enums.StatusContato.EM_ANDAMENTO);
            contatoRepository.save(contato);
        }
        return ndaRepository.save(nda);
    }

    /**
     * Libera detalhes técnicos do projeto somente se existir
     * contato com NDA ASSINADO entre o visitante e o dono do projeto.
     */
    public br.edu.recife.cais.model.dto.ProjetoResposta detalhesComNda(Long idProjeto) {
        Projeto projeto = projetoService.consultar(idProjeto);
        Long visitante = authContext.idAtual();
        Long dono = projetoService.dono(projeto);
        boolean autorizado = visitante.equals(dono) || contatoRepository.findAll().stream()
                .filter(c -> c.getIdMatch() != null && c.getStatusNda() == StatusNda.ASSINADO
                    && ((c.getIdOrigem().equals(visitante) && c.getIdDestino().equals(dono))
                        || (c.getIdDestino().equals(visitante) && c.getIdOrigem().equals(dono))))
                .anyMatch(c -> idProjeto.equals(matchingService.buscar(c.getIdMatch()).getIdProjeto())
                        && ndaRepository.findByIdContato(c.getId()).map(n -> n.getStatus() == StatusNda.ASSINADO).orElse(false));
        if (!autorizado) throw new AcessoNegadoException("Detalhes exigem NDA assinado pelas duas partes do projeto.");
        return br.edu.recife.cais.model.dto.ProjetoResposta.de(projeto, true);
    }

    public Contato buscar(Long id) {
        Contato c = contatoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Contato nao encontrado: " + id));
        Long atual = authContext.idAtual();
        if (!c.getIdOrigem().equals(atual) && !c.getIdDestino().equals(atual))
            throw new AcessoNegadoException("Contato restrito as partes.");
        return c;
    }

    public Nda buscarNda(Long idContato) {
        buscar(idContato);
        return ndaRepository.findByIdContato(idContato).orElseThrow(() -> new RecursoNaoEncontradoException("NDA nao encontrado."));
    }

    public List<Contato> doUsuario(Long idUsuario) {
        List<Contato> todos = contatoRepository.findAll();
        return todos.stream()
                .filter(c -> c.getIdOrigem().equals(idUsuario) || c.getIdDestino().equals(idUsuario))
                .toList();
    }

    // ---------- Consultas para regras de negócio no controller ----------

    public boolean destinoExiste(Long idDestino) {
        return usuarioRepository.existsById(idDestino);
    }

    public boolean partesDoMatch(Long idMatch, Long idA, Long idB) {
        var match = matchingService.buscar(idMatch);
        Long a = matchingService.donoDemanda(match), b = matchingService.donoCandidato(match);
        return (a.equals(idA) && b.equals(idB)) || (b.equals(idA) && a.equals(idB));
    }

    public Match match(Long idMatch) {
        return matchingService.buscar(idMatch);
    }

    public boolean ehParteDoContato(Long idContato, Long idUsuario) {
        Contato c = contatoRepository.findById(idContato)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Contato nao encontrado: " + idContato));
        return c.getIdOrigem().equals(idUsuario) || c.getIdDestino().equals(idUsuario);
    }

    /** Persistência pura — regras de fluxo ficam no controller. */
    @Transactional
    public Contato salvarContato(Contato contato, boolean exigeNda) {
        if (exigeNda) {
            contato.setStatusNda(StatusNda.PENDENTE);
            contato.setStatusContato(br.edu.recife.cais.model.enums.StatusContato.BLOQUEADO);
            Contato salvo = contatoRepository.save(contato);
            ndaRepository.save(new Nda(salvo.getId()));
            return salvo;
        }
        return contatoRepository.save(contato);
    }

    /** Persistência pura da assinatura de NDA. */
    @Transactional
    public Nda assinarNda(Contato contato, Long idAssinante) {
        Nda nda = ndaRepository.bloquearPorContato(contato.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "NDA nao encontrado para este contato."));
        nda.assinar(contato.getIdOrigem().equals(idAssinante));
        if (nda.getStatus() == StatusNda.ASSINADO) {
            contato.setStatusNda(StatusNda.ASSINADO);
            contato.setStatusContato(br.edu.recife.cais.model.enums.StatusContato.EM_ANDAMENTO);
            contatoRepository.save(contato);
        }
        return ndaRepository.save(nda);
    }

    public Contato buscarSemRegra(Long id) {
        return contatoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Contato nao encontrado: " + id));
    }

    /** Regra de negócio: visitante é autor ou tem NDA bilateral assinado no projeto. */
    public boolean autorizadoDetalhes(Long idProjeto, Long visitante) {
        Projeto projeto = projetoService.consultar(idProjeto);
        Long dono = projetoService.dono(projeto);
        if (visitante.equals(dono)) return true;
        return contatoRepository.findAll().stream()
                .filter(c -> c.getIdMatch() != null && c.getStatusNda() == StatusNda.ASSINADO
                    && ((c.getIdOrigem().equals(visitante) && c.getIdDestino().equals(dono))
                        || (c.getIdDestino().equals(visitante) && c.getIdOrigem().equals(dono))))
                .anyMatch(c -> idProjeto.equals(matchingService.buscar(c.getIdMatch()).getIdProjeto())
                        && ndaRepository.findByIdContato(c.getId()).map(n -> n.getStatus() == StatusNda.ASSINADO).orElse(false));
    }

    public br.edu.recife.cais.model.dto.ProjetoResposta detalhesAutorizados(Long idProjeto) {
        Projeto projeto = projetoService.consultar(idProjeto);
        return br.edu.recife.cais.model.dto.ProjetoResposta.de(projeto, true);
    }

    public boolean ndaAssinadoNoContato(Long idContato) {
        return ndaRepository.findByIdContato(idContato)
                .map(n -> n.getStatus() == StatusNda.ASSINADO)
                .orElse(false);
    }

    public Nda ndaDoContato(Long idContato) {
        return ndaRepository.findByIdContato(idContato)
                .orElseThrow(() -> new RecursoNaoEncontradoException("NDA nao encontrado."));
    }
}
