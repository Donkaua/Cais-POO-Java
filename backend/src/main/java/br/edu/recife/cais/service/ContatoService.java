package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.Contato;
import br.edu.recife.cais.domain.Nda;
import br.edu.recife.cais.domain.Projeto;
import br.edu.recife.cais.domain.enums.StatusNda;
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

    public ContatoService(ContatoRepository contatoRepository, NdaRepository ndaRepository,
                          ProjetoService projetoService,
                          PerfilPesquisadorRepository perfilRepository, AuthContext authContext) {
        this.contatoRepository = contatoRepository;
        this.ndaRepository = ndaRepository;
        this.projetoService = projetoService;
        this.perfilRepository = perfilRepository;
        this.authContext = authContext;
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
        Contato contato = new Contato(idOrigem, idDestino, idMatch);
        if (exigeNda) {
            contato.setStatusNda(StatusNda.PENDENTE);
            contato.setStatusContato(br.edu.recife.cais.domain.enums.StatusContato.BLOQUEADO);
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
        Nda nda = ndaRepository.findByIdContato(idContato)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "NDA nao encontrado para este contato."));
        nda.assinar();
        contato.setStatusNda(StatusNda.ASSINADO);
        contato.setStatusContato(br.edu.recife.cais.domain.enums.StatusContato.EM_ANDAMENTO);
        contatoRepository.save(contato);
        return ndaRepository.save(nda);
    }

    /**
     * Libera detalhes técnicos do projeto somente se existir
     * contato com NDA ASSINADO entre o visitante e o dono do projeto.
     */
    public Projeto detalhesComNda(Long idProjeto) {
        Projeto projeto = projetoService.buscar(idProjeto);
        Long idVisitante = authContext.idAtual();

        var perfilDono = perfilRepository.findById(projeto.getIdPerfil())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Perfil dono do projeto nao encontrado."));
        Long idDono = perfilDono.getIdUsuario();

        boolean ndaAssinado = idVisitante.equals(idDono)
                || contatoRepository.findAll().stream()
                        .anyMatch(c -> c.getStatusNda() == StatusNda.ASSINADO
                                && ((c.getIdOrigem().equals(idVisitante)
                                     && c.getIdDestino().equals(idDono))
                                    || (c.getIdOrigem().equals(idDono)
                                        && c.getIdDestino().equals(idVisitante))));

        return projetoService.detalhesProtegidos(idProjeto, ndaAssinado);
    }

    public Contato buscar(Long id) {
        return contatoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Contato nao encontrado: " + id));
    }

    public Nda buscarNda(Long idContato) {
        return ndaRepository.findByIdContato(idContato)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "NDA nao encontrado para o contato " + idContato));
    }

    public List<Contato> doUsuario(Long idUsuario) {
        List<Contato> todos = contatoRepository.findAll();
        return todos.stream()
                .filter(c -> c.getIdOrigem().equals(idUsuario) || c.getIdDestino().equals(idUsuario))
                .toList();
    }
}
