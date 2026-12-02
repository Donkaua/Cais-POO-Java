package br.edu.recife.cais.service;

import br.edu.recife.cais.model.Demanda;
import br.edu.recife.cais.model.PerfilPesquisador;
import br.edu.recife.cais.model.Projeto;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.model.enums.TipoDemanda;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.exception.ConflitoException;
import br.edu.recife.cais.repository.DemandaRepository;
import br.edu.recife.cais.repository.MatchRepository;
import br.edu.recife.cais.repository.PerfilPesquisadorRepository;
import br.edu.recife.cais.repository.ProjetoRepository;
import br.edu.recife.cais.security.AuthContext;
import br.edu.recife.cais.service.ia.ServicoIAMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchingServiceTest {

    @Mock private MatchRepository matchRepository;
    @Mock private ProjetoRepository projetoRepository;
    @Mock private PerfilPesquisadorRepository perfilRepository;
    @Mock private DemandaRepository demandaRepository;
    @Mock private AuthContext authContext;

    private MatchingService matchingService;
    private final ServicoIAMock ia = new ServicoIAMock();

    @BeforeEach
    void setUp() {
        DemandaService demandaService = new DemandaService(demandaRepository, ia, authContext);
        matchingService = new MatchingService(matchRepository, projetoRepository,
                perfilRepository, ia, demandaService, authContext);
    }

    @Test
    void scoreMaximoQuandoMesmaAreaEDeusComuns() {
        BigDecimal score = matchingService.calcularScore(
                List.of("ODS-11", "ODS-09"), "Ciência da Computação",
                List.of("ODS-11", "ODS-09"), "Ciência da Computação");
        assertEquals(0, score.compareTo(new BigDecimal("100.00")));
    }

    @Test
    void scoreZeroSemSobreposicaoEDiferentesAreas() {
        BigDecimal score = matchingService.calcularScore(
                List.of("ODS-06"), "Engenharia Ambiental",
                List.of("ODS-04"), "Pedagogia");
        assertEquals(0, score.doubleValue());
    }

    @Test
    void scoreParcialComUmOdsEmComum() {
        // Jaccard = 1/(1+1-1) = 1 → 70 pontos; áreas diferentes sem bônus
        BigDecimal score = matchingService.calcularScore(
                List.of("ODS-11"), "Computação",
                List.of("ODS-11"), "Saúde");
        assertEquals(70.0, score.doubleValue(), 0.01);
    }

    @Test
    void scoreDeveSerProporcionalAoOverlap() {
        // ODS comuns=1, total=3 (2+2-1) → 70/3 ≈ 23.33
        BigDecimal score = matchingService.calcularScore(
                List.of("ODS-11", "ODS-06"), "Computação",
                List.of("ODS-11", "ODS-04"), "Saúde");
        assertEquals(23.33, score.doubleValue(), 0.01);
    }

    @Test
    void rankingOrdenaPorScoreDecrescente() {
        var m1 = new br.edu.recife.cais.model.Match(1L, 1L, null,
                new BigDecimal("40.00"), "b");
        var m2 = new br.edu.recife.cais.model.Match(1L, 2L, null,
                new BigDecimal("90.00"), "a");
        var m3 = new br.edu.recife.cais.model.Match(1L, 3L, null,
                new BigDecimal("65.00"), "c");

        var ranking = matchingService.ranking(List.of(m1, m2, m3));

        assertEquals(new BigDecimal("90.00"), ranking.get(0).getScoreCompatibilidade());
        assertEquals(new BigDecimal("65.00"), ranking.get(1).getScoreCompatibilidade());
        assertEquals(new BigDecimal("40.00"), ranking.get(2).getScoreCompatibilidade());
    }

    @Test
    void justificativaIaDeveSerGerada() {
        String justificativa = ia.gerarJustificativaMatch(
                "Alagamentos", "Engenharia Ambiental",
                "Saneamento periférico", "Engenharia Ambiental",
                List.of("ODS-11", "ODS-06"));
        assertTrue(justificativa.contains("ODS em comum"));
        assertTrue(justificativa.contains("Mesma área"));
    }

    @Test
    void matchDeveExigirSolucao() {
        assertThrows(IllegalArgumentException.class, () ->
                new br.edu.recife.cais.model.Match(1L, null, null,
                        BigDecimal.TEN, "sem solução"));
    }

    @Test
    void scoreForaDoIntervaloEhRejeitadoPeloDominio() {
        assertThrows(IllegalArgumentException.class, () ->
                new br.edu.recife.cais.model.Match(1L, 1L, null,
                        new BigDecimal("150"), "fora do range"));
    }
}
