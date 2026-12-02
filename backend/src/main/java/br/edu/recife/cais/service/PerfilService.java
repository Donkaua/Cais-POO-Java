package br.edu.recife.cais.service;

import br.edu.recife.cais.model.PerfilPesquisador;
import br.edu.recife.cais.model.Usuario;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.Visibilidade;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RecursoNaoEncontradoException;
import br.edu.recife.cais.repository.PerfilPesquisadorRepository;
import br.edu.recife.cais.repository.UsuarioRepository;
import br.edu.recife.cais.interfaces.ServicoIA;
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
    private final ServicoIA ia;

    public PerfilService(PerfilPesquisadorRepository perfilRepository,
                         UsuarioRepository usuarioRepository, ServicoIA ia) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
        this.ia = ia;
    }

    @Transactional
    public PerfilPesquisador criar(Long idUsuarioCriador, String instituicao,
                                   String areaConhecimento, String linkLattes, java.util.Set<String> tagsOds) {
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
        if (tagsOds != null && !tagsOds.isEmpty()) perfil.substituirOds(tagsOds);
        return perfilRepository.save(perfil);
    }

    @Transactional
    public PerfilPesquisador atualizarResumo(Long idPerfil, Long idUsuarioAtual, String novoResumo) {
        PerfilPesquisador perfil = buscar(idPerfil);
        verificarDono(perfil, idUsuarioAtual);
        if (novoResumo == null || novoResumo.isBlank() || novoResumo.length() > 2000) {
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

    @Transactional
    public PerfilPesquisador atualizarDados(Long idPerfil, Long idUsuarioAtual, String instituicao,
                                            String area, String lattes, java.util.Set<String> ods) {
        PerfilPesquisador perfil = buscar(idPerfil);
        verificarDono(perfil, idUsuarioAtual);
        if (instituicao == null || instituicao.isBlank() || area == null || area.isBlank()) {
            throw new IllegalArgumentException("Instituicao e area sao obrigatorias.");
        }
        perfil.substituirOds(ods);
        perfil.setInstituicao(instituicao);
        perfil.setAreaConhecimento(area);
        perfil.setLinkLattes(lattes);
        return perfilRepository.save(perfil);
    }

    private void verificarDono(PerfilPesquisador perfil, Long idUsuarioAtual) {
        if (!perfil.getIdUsuario().equals(idUsuarioAtual)) {
            throw new AcessoNegadoException("Apenas o dono do perfil pode altera-lo.");
        }
    }

    /** Regra de negócio exposta para o controller. */
    public void exigirDono(PerfilPesquisador perfil, Long idUsuarioAtual) {
        verificarDono(perfil, idUsuarioAtual);
    }

    public boolean souDono(PerfilPesquisador perfil, Long idUsuarioAtual) {
        return perfil.getIdUsuario().equals(idUsuarioAtual);
    }

    public boolean usuarioJaTemPerfil(Long idUsuario) {
        return perfilRepository.findByIdUsuario(idUsuario).isPresent();
    }

    public boolean ehPesquisador(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .map(u -> u.getTipoConta() == TipoConta.PESQUISADOR)
                .orElse(false);
    }

    public boolean resumoValido(String novoResumo) {
        return novoResumo != null && !novoResumo.isBlank() && novoResumo.length() <= 2000;
    }

    public boolean temResumoSugeridoIa(PerfilPesquisador perfil) {
        return perfil.getResumoSugeridoIa() != null && !perfil.getResumoSugeridoIa().isBlank();
    }

    public Optional<PerfilPesquisador> porUsuario(Long idUsuario) {
        return perfilRepository.findByIdUsuario(idUsuario);
    }
}
