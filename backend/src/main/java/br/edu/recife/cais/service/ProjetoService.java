package br.edu.recife.cais.service;

import br.edu.recife.cais.model.PerfilPesquisador;
import br.edu.recife.cais.model.Projeto;
import br.edu.recife.cais.model.enums.StatusPublicacao;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.ProjetoRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.interfaces.ServicoIA;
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
    private final ServicoIA ia;
    private final AuthContext authContext;

    public ProjetoService(ProjetoRepository projetoRepository, PerfilService perfilService,
                          ServicoIA ia, AuthContext authContext) {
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
        exigirDono(projeto);
        projeto.substituirOds(novasTags); // edição manual sobrepõe IA
        return projetoRepository.save(projeto);
    }

    @Transactional
    public Projeto publicar(Long idProjeto) {
        Projeto projeto = buscar(idProjeto);
        exigirDono(projeto);
        if (projeto.getResumoAcademico() == null || projeto.getResumoAcademico().isBlank()) {
            throw new br.edu.recife.cais.exception.RegraNegocioException(
                    "Resumo academico obrigatorio para publicar.");
        }
        projeto.setStatusPublicacao(StatusPublicacao.PUBLICADO);
        return projetoRepository.save(projeto);
    }

    public Long dono(Projeto projeto) {
        return perfilService.buscar(projeto.getIdPerfil()).getIdUsuario();
    }

    public void exigirDono(Projeto projeto) {
        if (!dono(projeto).equals(authContext.idAtual())) {
            throw new AcessoNegadoException("Apenas o autor pode alterar o projeto.");
        }
    }

    public boolean souDono(Projeto projeto) {
        return dono(projeto).equals(authContext.idAtual());
    }

    public boolean souDonoOuAdmin(Projeto projeto) {
        return souDono(projeto) || authContext.tipoContaAtual() == br.edu.recife.cais.model.enums.TipoConta.ADMIN;
    }

    public boolean resumoPreenchido(Projeto projeto) {
        return projeto.getResumoAcademico() != null && !projeto.getResumoAcademico().isBlank();
    }

    /** Persistência pura — regras de fluxo ficam no controller. */
    @Transactional
    public Projeto salvar(Projeto projeto) {
        return projetoRepository.save(projeto);
    }

    @Transactional
    public void remover(Projeto projeto) {
        projetoRepository.delete(projeto);
    }

    public boolean visivel(Projeto projeto, AuthContext.UsuarioAtual visitante) {
        PerfilPesquisador perfil = perfilService.buscar(projeto.getIdPerfil());
        if (visitante != null && perfil.getIdUsuario().equals(visitante.id())) return true;
        return projeto.getStatusPublicacao() == StatusPublicacao.PUBLICADO
                && br.edu.recife.cais.model.dto.PerfilResposta.permite(perfil.getVisibilidadeProducao(), visitante, perfil.getIdUsuario());
    }

    public Projeto consultar(Long id) {
        Projeto projeto = buscar(id);
        if (!visivel(projeto, authContext.opcional())) throw new AcessoNegadoException("Projeto nao disponivel para este visitante.");
        return projeto;
    }

    @Transactional
    public Projeto atualizar(Long id, String titulo, String resumo, String area, Set<String> tags) {
        Projeto projeto = buscar(id);
        exigirDono(projeto);
        projeto.substituirOds(tags);
        projeto.setTitulo(titulo);
        projeto.setResumoAcademico(resumo);
        projeto.setAreaConhecimento(area);
        projeto.setResumoMercadologicoIa(ia.traduzirParaMercado(resumo));
        return projetoRepository.save(projeto);
    }

    @Transactional
    public Projeto atualizarDetalhes(Long id, String detalhes) {
        Projeto projeto = buscar(id);
        exigirDono(projeto);
        if (detalhes != null && detalhes.length() > 4000) throw new IllegalArgumentException("Detalhes excedem 4000 caracteres.");
        projeto.setDetalhesTecnicos(detalhes);
        return projetoRepository.save(projeto);
    }

    public Projeto buscar(Long idProjeto) {
        return projetoRepository.findById(idProjeto)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Projeto nao encontrado: " + idProjeto));
    }

    public List<Projeto> porPerfil(Long idPerfil) {
        return projetoRepository.findByIdPerfil(idPerfil).stream().filter(p -> visivel(p, authContext.opcional())).toList();
    }

    public List<Projeto> publicados() {
        return projetoRepository.findByStatusPublicacao(StatusPublicacao.PUBLICADO).stream().filter(p -> visivel(p, authContext.opcional())).toList();
    }

    @Transactional
    public void removerProjetoSeAutor(Long idProjeto) {
        Projeto projeto = buscar(idProjeto);
        Long idAtual = authContext.idAtual();
        var tipo = authContext.tipoContaAtual();
        boolean dono = projeto.getIdPerfil() != null && perfilService.buscar(projeto.getIdPerfil())
                .getIdUsuario().equals(idAtual);
        if (!dono && tipo != br.edu.recife.cais.model.enums.TipoConta.ADMIN) {
            throw new AcessoNegadoException("Apenas o dono ou administrador pode remover o projeto.");
        }
        projetoRepository.delete(projeto);
    }
}
