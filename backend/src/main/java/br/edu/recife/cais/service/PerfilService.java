package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.PerfilPesquisador;
import br.edu.recife.cais.domain.Usuario;
import br.edu.recife.cais.domain.enums.TipoConta;
import br.edu.recife.cais.domain.enums.Visibilidade;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.PerfilPesquisadorRepository;
import br.edu.recife.cais.repository.UsuarioRepository;
import br.edu.recife.cais.service.ia.ServicoIAMock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Estória 1 — Perfil do pesquisador (currículo vivo),
 * com visibilidade campo a campo e resumo revisado pelo usuário.
 */
@Service
public class PerfilService {

    private final PerfilPesquisadorRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicoIAMock ia;

    public PerfilService(PerfilPesquisadorRepository perfilRepository,
                         UsuarioRepository usuarioRepository, ServicoIAMock ia) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.ia = ia;
    }

    @Transactional
    public PerfilPesquisador criar(Long idUsuarioCriador, String instituicao,
                                   String areaConhecimento, String linkLattes) {
        Usuario dono = usuarioRepository.findById(idUsuarioCriador)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado."));
        if (dono.getTipoConta() != TipoConta.PESQUISADOR) {
            throw new AcessoNegadoException("Apenas contas PESQUISADOR podem criar perfil de pesquisador.");
        }
        if (perfilRepository.findByIdUsuario(idUsuarioCriador).isPresent()) {
            throw new br.edu.recife.cais.exception.ConflitoException(
                    "Este usuario ja possui perfil de pesquisador.");
        }
        PerfilPesquisador perfil = new PerfilPesquisador(idUsuarioCriador, instituicao, areaConhecimento);
        perfil.setLinkLattes(linkLattes);
        return perfilRepository.save(perfil);
    }

    @Transactional
    public PerfilPesquisador atualizarResumo(Long idPerfil, Long idUsuarioAtual, String novoResumo) {
        PerfilPesquisador perfil = buscar(idPerfil);
        verificarDono(perfil, idUsuarioAtual);
        if (novoResumo == null || novoResumo.isBlank()) {
            throw new br.edu.recife.cais.exception.RegraNegocioException(
                    "O resumo nao pode ser vazio.");
        }
        perfil.setResumoSugeridoIa(ia.sugerirResumoPublico(novoResumo));
        perfil.setResumoPublico(novoResumo);
        perfil.setResumoAprovado(true); // publicação só após revisão/aprovação do pesquisador
        return perfilRepository.save(perfil);
    }

    /**
     * Resumo sugerido pela IA permanece em rascunho até o pesquisador aprovar.
     */
    @Transactional
    public PerfilPesquisador aprovarResumoIa(Long idPerfil, Long idUsuarioAtual) {
        PerfilPesquisador perfil = buscar(idPerfil);
        verificarDono(perfil, idUsuarioAtual);
        if (perfil.getResumoSugeridoIa() == null || perfil.getResumoSugeridoIa().isBlank()) {
            throw new br.edu.recife.cais.exception.RegraNegocioException(
                    "Nao ha resumo sugerido pela IA para aprovar.");
        }
        perfil.setResumoPublico(perfil.getResumoSugeridoIa());
        perfil.setResumoAprovado(true);
        return perfilRepository.save(perfil);
    }

    @Transactional
    public PerfilPesquisador atualizarVisibilidade(Long idPerfil, Long idUsuarioAtual,
                                                   Visibilidade resumo, Visibilidade contato,
                                                   Visibilidade producao) {
        PerfilPesquisador perfil = buscar(idPerfil);
        verificarDono(perfil, idUsuarioAtual);
        if (resumo != null) {
            perfil.setVisibilidadeResumo(resumo);
        }
        if (contato != null) {
            perfil.setVisibilidadeContato(contato);
        }
        if (producao != null) {
            perfil.setVisibilidadeProducao(producao);
        }
        return perfilRepository.save(perfil);
    }

    public PerfilPesquisador buscar(Long idPerfil) {
        return perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Perfil nao encontrado: " + idPerfil));
    }

    /**
     * Exibição conforme nível de visibilidade do visitante (LGPD).
     * visitante null = anônimo; só campos PUBLICO aparecem.
     */
    public PerfilPesquisador visaoParaVisitante(Long idPerfil, TipoConta tipoVisitante) {
        PerfilPesquisador perfil = buscar(idPerfil);
        boolean recrutadorAutenticado = tipoVisitante == TipoConta.EMPRESA
                || tipoVisitante == TipoConta.GOVERNO
                || tipoVisitante == TipoConta.INSTITUICAO;

        if (!permite(perfil.getVisibilidadeResumo(), recrutadorAutenticado)) {
            perfil.setResumoPublico(null);
            perfil.setResumoSugeridoIa(null);
        }
        if (!permite(perfil.getVisibilidadeContato(), recrutadorAutenticado)) {
            perfil.setLinkLattes(null);
        }
        if (!permite(perfil.getVisibilidadeProducao(), recrutadorAutenticado)) {
            perfil.getTagsOdsSet().clear();
        }
        return perfil;
    }

    private boolean permite(Visibilidade visibilidade, boolean recrutadorAutenticado) {
        return switch (visibilidade) {
            case PUBLICO -> true;
            case RECRUTADOR -> recrutadorAutenticado;
            case PRIVADO -> false;
        };
    }

    private void verificarDono(PerfilPesquisador perfil, Long idUsuarioAtual) {
        if (!perfil.getIdUsuario().equals(idUsuarioAtual)) {
            throw new AcessoNegadoException("Apenas o dono do perfil pode altera-lo.");
        }
    }

    public Optional<PerfilPesquisador> porUsuario(Long idUsuario) {
        return perfilRepository.findByIdUsuario(idUsuario);
    }
}
