package br.edu.recife.cais.service;

import br.edu.recife.cais.domain.Publicacao;
import br.edu.recife.cais.domain.enums.StatusModeracao;
import br.edu.recife.cais.domain.enums.TipoConta;
import br.edu.recife.cais.domain.enums.TipoConteudo;
import br.edu.recife.cais.domain.enums.TipoDemanda;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.RegraNegocioException;
import br.edu.recife.cais.repository.PublicacaoRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.ia.ServicoIAMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegrasNegocioTest {

    @Mock private PublicacaoRepository publicacaoRepository;
    @Mock private AuthContext authContext;
    @Mock private br.edu.recife.cais.repository.DemandaRepository demandaRepository;
    @Mock private br.edu.recife.cais.repository.UsuarioRepository usuarioRepository;
    @Mock private br.edu.recife.cais.repository.PerfilPesquisadorRepository perfilRepository;
    @Mock private br.edu.recife.cais.repository.ProjetoRepository projetoRepository;
    @Mock private br.edu.recife.cais.repository.MatchRepository matchRepository;
    @Mock private br.edu.recife.cais.repository.ContatoRepository contatoRepository;
    @Mock private br.edu.recife.cais.repository.NdaRepository ndaRepository;
    @Mock private br.edu.recife.cais.repository.ContratacaoRepository contratacaoRepository;
    @Mock private br.edu.recife.cais.repository.KpiRepository kpiRepository;
    @Mock private br.edu.recife.cais.repository.UsuarioRepository userRepo;
    @Mock private br.edu.recife.cais.repository.PlanoAssinaturaRepository planoRepository;
    @Mock private br.edu.recife.cais.repository.ImpulsionamentoRepository impulsionamentoRepository;

    private final ServicoIAMock ia = new ServicoIAMock();

    private PublicacaoService publicacaoService;
    private DemandaService demandaService;
    private ContratacaoService contratacaoService;
    private KpiService kpiService;
    private MonetizacaoService monetizacaoService;

    @BeforeEach
    void setUp() {
        publicacaoService = new PublicacaoService(publicacaoRepository, ia, authContext);
        demandaService = new DemandaService(demandaRepository, ia, authContext);
        contratacaoService = new ContratacaoService(contratacaoRepository, null, authContext);
        kpiService = new KpiService(kpiRepository, matchRepository, contatoRepository,
                projetoRepository, demandaRepository, usuarioRepository, authContext);
        monetizacaoService = new MonetizacaoService(planoRepository, impulsionamentoRepository,
                publicacaoRepository, authContext);
    }

    // ----- Estória 3: bloqueio de seção incompatível com o papel -----

    @Test
    void pesquisadorNaoPodePublicarVaga() {
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1000L, "a@ufpe.br", TipoConta.PESQUISADOR));

        AcessoNegadoException erro = assertThrows(AcessoNegadoException.class,
                () -> publicacaoService.publicar(TipoConteudo.VAGA, "Vaga", "Conteudo"));
        assertTrue(erro.getMessage().contains("nao pode publicar"));
    }

    @Test
    void empresaNaoPodePublicarPesquisaNoFeed() {
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1010L, "e@empresa.br", TipoConta.EMPRESA));

        assertThrows(AcessoNegadoException.class,
                () -> publicacaoService.publicar(TipoConteudo.PESQUISA, "Titulo", "Corpo"));
    }

    @Test
    void empresaPodePublicarEdital() {
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1010L, "e@empresa.br", TipoConta.EMPRESA));
        when(publicacaoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Publicacao p = publicacaoService.publicar(TipoConteudo.EDITAL, "Edital 01", "Chamada publica");
        assertEquals(StatusModeracao.APROVADO, p.getStatusModeracao());
        assertEquals("Editais/Vagas", p.getSecaoFeed());
    }

    @Test
    void conteudoComSpamDeveSerSinalizadoParaRevisao() {
        PublicacaoService.FILA_MODERACAO.limpar();
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1010L, "e@empresa.br", TipoConta.EMPRESA));
        when(publicacaoRepository.save(any())).thenAnswer(inv -> {
            Publicacao p = inv.getArgument(0);
            p.setId(77L);
            return p;
        });

        Publicacao p = publicacaoService.publicar(TipoConteudo.VAGA,
                "Ganhe dinheiro rapido", "Clique aqui e ganhe dinheiro agora");
        assertEquals(StatusModeracao.SINALIZADO, p.getStatusModeracao());
        assertFalse(PublicacaoService.FILA_MODERACAO.estaVazia());
        assertEquals(77L, PublicacaoService.FILA_MODERACAO.consultarInicio());
        PublicacaoService.FILA_MODERACAO.limpar();
    }

    // ----- Estória 5: demanda exige papel e campos -----

    @Test
    void pesquisadorNaoPodeCriarDemanda() {
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1000L, "a@ufpe.br", TipoConta.PESQUISADOR));

        assertThrows(AcessoNegadoException.class, () -> demandaService.criar(
                TipoDemanda.DESAFIO, "Titulo", "Descricao", "TI", null));
    }

    @Test
    void demandaSemDescricaoDeveFalhar() {
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1010L, "e@empresa.br", TipoConta.EMPRESA));

        assertThrows(RegraNegocioException.class, () -> demandaService.criar(
                TipoDemanda.DESAFIO, "Titulo", "  ", "TI", null));
    }

    @Test
    void demandaSemTituloDeveFalhar() {
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1020L, "c@recife.gov", TipoConta.GOVERNO));

        assertThrows(RegraNegocioException.class, () -> demandaService.criar(
                TipoDemanda.VAGA, " ", "Descricao valida", "TI", null));
    }

    // ----- Estória 8: contratação exige match válido e papel -----

    @Test
    void pesquisadorNaoPodeAbrirContratacao() {
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1000L, "a@ufpe.br", TipoConta.PESQUISADOR));

        assertThrows(AcessoNegadoException.class,
                () -> contratacaoService.abrir(1L, br.edu.recife.cais.domain.enums.TipoOportunidade.VAGA));
    }

    @Test
    void contratacaoComMatchInexistenteDeveFalhar() {
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1010L, "e@empresa.br", TipoConta.EMPRESA));
        when(matchRepository.findById(999L)).thenReturn(java.util.Optional.empty());

        // MatchingService real com mock de repository
        var matching = new MatchingService(matchRepository, projetoRepository,
                perfilRepository, ia, demandaService);
        var svc = new ContratacaoService(contratacaoRepository, matching, authContext);

        assertThrows(br.edu.recife.cais.exception.RecursoNaoEncontradoException.class,
                () -> svc.abrir(999L, br.edu.recife.cais.domain.enums.TipoOportunidade.PILOTO));
    }

    // ----- Estória 9: KPI restrito a perfis autorizados -----

    @Test
    void pesquisadorNaoPodeAcessarKpis() {
        when(authContext.tipoContaAtual()).thenReturn(TipoConta.PESQUISADOR);

        assertThrows(AcessoNegadoException.class, () -> kpiService.consultar(null, null, null));
    }

    @Test
    void adminPodeAcessarKpis() {
        when(authContext.tipoContaAtual()).thenReturn(TipoConta.ADMIN);
        when(kpiRepository.findAll()).thenReturn(java.util.List.of());

        assertTrue(kpiService.consultar(null, null, null).isEmpty());
    }

    // ----- Estória 11: impulsionamento exige plano PLUS -----

    @Test
    void impulsionarSemPlanoPlusDeveFalhar() {
        when(authContext.atual()).thenReturn(
                new AuthContext.UsuarioAtual(1000L, "a@ufpe.br", TipoConta.PESQUISADOR));
        when(planoRepository.findByIdAssinante(1000L)).thenReturn(java.util.List.of());

        AcessoNegadoException erro = assertThrows(AcessoNegadoException.class,
                () -> monetizacaoService.impulsionar(1L));
        assertTrue(erro.getMessage().contains("PLUS"));
    }

    @Test
    void impulsionamentoNaoTemQualquerLigacaoComScore() {
        // Garantia técnica: MonetizacaoService não depende de MatchingService.
        var campos = MonetizacaoService.class.getDeclaredFields();
        for (var campo : campos) {
            assertNotEquals(MatchingService.class, campo.getType(),
                    "MonetizacaoService nao deve referenciar MatchingService");
        }
    }

    // ----- IA simulada -----

    @Test
    void iaMockTraduzParaLinguagemDeMercado() {
        String traducao = ia.traduzirParaMercado("Redes neurais para previsao de trafego.");
        assertNotNull(traducao);
        assertTrue(traducao.contains("Solucao pronta") || traducao.contains("Solução pronta"));
    }

    @Test
    void iaMockSugereOdsPorPalavraChave() {
        var tags = ia.sugerirTagsOds("tratamento de agua e saneamento urbano", "Engenharia");
        assertTrue(tags.contains("ODS-06"));
    }

    @Test
    void iaMockModeraSpam() {
        var resultado = ia.moderar("Oferta", "clique aqui e ganhe dinheiro");
        assertTrue(resultado.sinalizar());
        assertEquals("SPAM_SUSPEITO", resultado.resultado());
    }
}
