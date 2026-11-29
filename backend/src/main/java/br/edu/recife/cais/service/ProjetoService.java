package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.PerfilPesquisador;
import br.edu.recife.cais.domain.Projeto;
import br.edu.recife.cais.domain.enums.StatusPublicacao;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.ProjetoRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.ia.ServicoIAMock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Estória 2 — Cadastro de projeto com tradução e categorização por IA.
 * Tags sugeridas permanecem editáveis pelo usuário.
 */
@Service
public class ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final PerfilService perfilService;
    private final ServicoIAMock ia;
    private final AuthContext authContext;

    public ProjetoService(ProjetoRepository projetoRepository, PerfilService perfilService,
                          ServicoIAMock ia, AuthContext authContext) {
        this.projetoRepository = projetoRepository;
        this.perfilService = perfilService;
        this.ia = ia;
        this.authContext = authContext;
    }

    @Transactional
    public Projeto criar(String titulo, String resumoAcademico, String areaConhecimento,
                         Set<String> tagsOds) {
        Long idUsuario = authContext.idAtual();
        PerfilPesquisador perfil = perfilService.porUsuario(idUsuario)
                .orElseThrow(() -> new AcessoNegadoException(
                        "Criar projeto exige perfil de pesquisador completo."));

        Projeto projeto = new Projeto(perfil.getId(), titulo, resumoAcademico, areaConhecimento);
        projeto.setResumoMercadologicoIa(ia.traduzirParaMercado(resumoAcademico));

        List<String> sugeridas = ia.sugerirTagsOds(resumoAcademico, areaConhecimento);
        for (String ods : sugeridas) {
            projeto.adicionarOds(ods);
        }
        if (tagsOds != null) {
            tagsOds.forEach(projeto::adicionarOds); // usuário pode editar as sugestões
        }
        return projetoRepository.save(projeto);
    }

    @Transactional
    public Projeto atualizarTags(Long idProjeto, Set<String> novasTags) {
        Projeto projeto = buscar(idProjeto);
        projeto.substituirOds(novasTags); // edição manual sobrepõe IA
        return projetoRepository.save(projeto);
    }

    @Transactional
    public Projeto publicar(Long idProjeto) {
        Projeto projeto = buscar(idProjeto);
        if (projeto.getResumoAcademico() == null || projeto.getResumoAcademico().isBlank()) {
            throw new br.edu.recife.cais.exception.RegraNegocioException(
                    "Resumo academico obrigatorio para publicar.");
        }
        projeto.setStatusPublicacao(StatusPublicacao.PUBLICADO);
        return projetoRepository.save(projeto);
    }

    /**
     * Detalhes técnicos sensíveis: liberados apenas após NDA assinado
     * (regra da Estória 7 aplicada ao projeto).
     */
    public Projeto detalhesProtegidos(Long idProjeto, boolean ndaAssinado) {
        Projeto projeto = buscar(idProjeto);
        if (!ndaAssinado) {
            projeto.setDetalhesTecnicos(null);
        }
        return projeto;
    }

    public Projeto buscar(Long idProjeto) {
        return projetoRepository.findById(idProjeto)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Projeto nao encontrado: " + idProjeto));
    }

    public List<Projeto> porPerfil(Long idPerfil) {
        return projetoRepository.findByIdPerfil(idPerfil);
    }

    public List<Projeto> publicados() {
        return projetoRepository.findByStatusPublicacao(StatusPublicacao.PUBLICADO);
    }

    @Transactional
    public void removerProjetoSeAutor(Long idProjeto) {
        Projeto projeto = buscar(idProjeto);
        Long idAtual = authContext.idAtual();
        var tipo = authContext.tipoContaAtual();
        boolean dono = projeto.getIdPerfil() != null && perfilService.buscar(projeto.getIdPerfil())
                .getIdUsuario().equals(idAtual);
        if (!dono && tipo != br.edu.recife.cais.domain.enums.TipoConta.ADMIN) {
            throw new AcessoNegadoException("Apenas o dono ou administrador pode remover o projeto.");
        }
        projetoRepository.delete(projeto);
    }
}
