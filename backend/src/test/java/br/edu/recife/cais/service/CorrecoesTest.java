package br.edu.recife.cais.service;

import br.edu.recife.cais.model.*;
import br.edu.recife.cais.model.enums.*;
import br.edu.recife.cais.model.dto.PerfilResposta;
import br.edu.recife.cais.model.dto.ProjetoResposta;
import br.edu.recife.cais.exception.AcessoNegadoException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CorrecoesTest {
    @Test void cadastroAdminBloqueado() {
        var svc = new AuthService(mock(br.edu.recife.cais.repository.UsuarioRepository.class),
                mock(org.springframework.security.crypto.password.PasswordEncoder.class), mock(br.edu.recife.cais.security.JwtService.class));
        assertThrows(AcessoNegadoException.class, () -> svc.registrar("Teste", "teste@example.org", "senha123", TipoConta.ADMIN));
    }
    @Test void ndaPrecisaDuasPartes() {
        Nda nda = new Nda(1L);
        nda.assinar(true); nda.assinar(true);
        assertEquals(StatusNda.PENDENTE, nda.getStatus());
        nda.assinar(false);
        assertEquals(StatusNda.ASSINADO, nda.getStatus());
        assertNotNull(nda.getDataAssinatura());
    }
    @Test void perfilPrivadoNaoMudaEntidade() {
        PerfilPesquisador p = new PerfilPesquisador(1L, "UFPE", "TI");
        p.setVisibilidadeProducao(Visibilidade.PRIVADO); p.adicionarOds("ODS 9");
        p.setResumoSugeridoIa("Rascunho");
        assertTrue(PerfilResposta.de(p, null).tagsOds().isEmpty());
        assertNull(PerfilResposta.de(p, null).resumoSugeridoIa());
        assertEquals(java.util.List.of("ODS-09"), p.getTagsOds());
    }
    @Test void detalhesNaoSaemNaRespostaComum() {
        Projeto p = new Projeto(1L, "Titulo", "Resumo", "TI"); p.setDetalhesTecnicos("Segredo");
        assertNull(ProjetoResposta.de(p, false).detalhesTecnicos());
        assertEquals("Segredo", ProjetoResposta.de(p, true).detalhesTecnicos());
    }
    @Test void candidatoExclusivo() {
        assertThrows(IllegalArgumentException.class, () -> new Match(1L, 2L, 3L, BigDecimal.TEN, "teste"));
    }
    @Test void odsNormalizadaEValidada() {
        assertEquals("ODS-09", Ods.normalizar("ods 9"));
        assertThrows(IllegalArgumentException.class, () -> Ods.normalizar("ODS-18"));
    }
    @Test void naoDonoNaoPodeEditarProjeto() {
        var projetos = mock(br.edu.recife.cais.repository.ProjetoRepository.class);
        var perfis = mock(PerfilService.class);
        var auth = mock(br.edu.recife.cais.security.AuthContext.class);
        var svc = new ProjetoService(projetos, perfis, mock(br.edu.recife.cais.interfaces.ServicoIA.class), auth);
        var projeto = new Projeto(7L, "Titulo", "Resumo", "TI");
        when(projetos.findById(1L)).thenReturn(java.util.Optional.of(projeto));
        when(perfis.buscar(7L)).thenReturn(new PerfilPesquisador(100L, "UFPE", "TI"));
        when(auth.idAtual()).thenReturn(200L);
        assertThrows(AcessoNegadoException.class, () -> svc.atualizarTags(1L, java.util.Set.of("ODS-09")));
        verify(projetos, never()).save(any());
    }
    @Test void statusDeDemandaRespeitaFiltro() {
        var repo = mock(br.edu.recife.cais.repository.DemandaRepository.class);
        var svc = new DemandaService(repo, mock(br.edu.recife.cais.interfaces.ServicoIA.class), mock(br.edu.recife.cais.security.AuthContext.class));
        svc.porStatus(StatusDemanda.ENCERRADA);
        verify(repo).findByStatus(StatusDemanda.ENCERRADA);
        verify(repo, never()).findByStatus(StatusDemanda.ATIVA);
    }
    @Test void visitanteAnonimoNaoCausaConversaoDeEnum() {
        var ctx = org.springframework.security.core.context.SecurityContextHolder.getContext();
        try {
            ctx.setAuthentication(new org.springframework.security.authentication.AnonymousAuthenticationToken("chave", "anonymousUser",
                    java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ANONYMOUS"))));
            assertNull(new br.edu.recife.cais.security.AuthContext().opcional());
        } finally {
            org.springframework.security.core.context.SecurityContextHolder.clearContext();
        }
    }
    @Test void buscaVagaNaoRetornaProjetos() {
        var projetos = mock(br.edu.recife.cais.repository.ProjetoRepository.class);
        var demandas = mock(br.edu.recife.cais.repository.DemandaRepository.class);
        var perfis = mock(br.edu.recife.cais.repository.PerfilPesquisadorRepository.class);
        var pubs = mock(br.edu.recife.cais.repository.PublicacaoRepository.class);
        var vaga = new Publicacao(1L, TipoConteudo.VAGA, "Vaga Java", "Descricao");
        vaga.setStatusModeracao(StatusModeracao.APROVADO);
        when(pubs.findByStatusModeracao(StatusModeracao.APROVADO)).thenReturn(java.util.List.of(vaga));
        var svc = new BuscaService(projetos, demandas, perfis, pubs, mock(br.edu.recife.cais.repository.UsuarioRepository.class), mock(br.edu.recife.cais.security.AuthContext.class));
        var resultado = svc.buscar("Java", null, null, null, "VAGA");
        assertTrue(resultado.projetos().isEmpty());
        assertEquals(java.util.List.of(vaga), resultado.publicacoes());
        verifyNoInteractions(projetos);
    }
}
