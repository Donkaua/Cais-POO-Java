package br.edu.recife.cais.service;

import br.edu.recife.cais.model.Kpi;
import br.edu.recife.cais.model.enums.TipoConta;
import br.edu.recife.cais.exception.AcessoNegadoException;
import br.edu.recife.cais.repository.ContatoRepository;
import br.edu.recife.cais.repository.DemandaRepository;
import br.edu.recife.cais.repository.KpiRepository;
import br.edu.recife.cais.repository.MatchRepository;
import br.edu.recife.cais.repository.ProjetoRepository;
import br.edu.recife.cais.repository.UsuarioRepository;
import br.edu.recife.cais.security.AuthContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Estória 9 — KPIs de impacto e atividade.
 * Restrito a perfis autorizados (ADMIN/INSTITUICAO);
 * indicadores agregados, sem dados pessoais.
 */
@Service
public class KpiService {

    private final KpiRepository kpiRepository;
    private final MatchRepository matchRepository;
    private final ContatoRepository contatoRepository;
    private final ProjetoRepository projetoRepository;
    private final DemandaRepository demandaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuthContext authContext;

    public KpiService(KpiRepository kpiRepository, MatchRepository matchRepository,
                      ContatoRepository contatoRepository, ProjetoRepository projetoRepository,
                      DemandaRepository demandaRepository, UsuarioRepository usuarioRepository,
                      AuthContext authContext) {
        this.kpiRepository = kpiRepository;
        this.matchRepository = matchRepository;
        this.contatoRepository = contatoRepository;
        this.projetoRepository = projetoRepository;
        this.demandaRepository = demandaRepository;
        this.usuarioRepository = usuarioRepository;
        this.authContext = authContext;
    }

    private void exigirAcesso() {
        TipoConta tipo = authContext.tipoContaAtual();
        if (tipo != TipoConta.ADMIN && (tipo != TipoConta.INSTITUICAO
                || !usuarioRepository.findById(authContext.idAtual()).map(br.edu.recife.cais.model.Usuario::isVerificado).orElse(false))) {
            throw new AcessoNegadoException(
                    "Dashboard de KPIs restrito a perfis ADMIN e INSTITUICAO.");
        }
    }

    /** Recalcula KPIs do dia a partir dos eventos registrados. */
    @Transactional
    public List<Kpi> recalcular() {
        exigirAcesso();
        LocalDate hoje = LocalDate.now();

        upsert("MATCHES_GERADOS", BigDecimal.valueOf(matchRepository.count()), hoje, "GERAL");
        upsert("CONTATOS_SOLICITADOS", BigDecimal.valueOf(contatoRepository.count()), hoje, "GERAL");
        upsert("PROJETOS_ATIVOS", BigDecimal.valueOf(projetoRepository.findByStatusPublicacao(br.edu.recife.cais.model.enums.StatusPublicacao.PUBLICADO).size()), hoje, "PESQUISADOR");
        upsert("DEMANDAS_ATIVAS", BigDecimal.valueOf(demandaRepository.findByStatus(br.edu.recife.cais.model.enums.StatusDemanda.ATIVA).size()), hoje, "EMPRESA");
        upsert("USUARIOS_TOTAIS", BigDecimal.valueOf(usuarioRepository.count()), hoje, "GERAL");

        long contatos = contatoRepository.findAll().stream().map(br.edu.recife.cais.model.Contato::getIdMatch)
                .filter(java.util.Objects::nonNull).distinct().count();
        long matches = matchRepository.count();
        BigDecimal taxa = matches == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(contatos * 100.0 / matches).setScale(2, RoundingMode.HALF_UP);
        upsert("TAXA_CONVERSION_MATCH", taxa, hoje, "EMPRESA");

        return kpiRepository.findByPeriodo(hoje);
    }

    private void upsert(String tipo, BigDecimal valor, LocalDate periodo, String segmento) {
        List<Kpi> existentes = kpiRepository.findByPeriodo(periodo).stream()
                .filter(k -> k.getTipoKpi().equals(tipo) && k.getSegmento().equals(segmento))
                .toList();
        if (existentes.isEmpty()) {
            kpiRepository.save(new Kpi(tipo, valor, periodo, segmento));
        } else {
            Kpi kpi = existentes.get(0);
            kpi.setValor(valor);
            kpiRepository.save(kpi);
        }
    }

    public List<Kpi> consultar(LocalDate inicio, LocalDate fim, String segmento) {
        exigirAcesso();
        List<Kpi> kpis = inicio != null && fim != null
                ? kpiRepository.findByPeriodoBetween(inicio, fim)
                : kpiRepository.findAll();
        if (segmento != null && !segmento.isBlank()) {
            kpis = kpis.stream().filter(k -> k.getSegmento().equalsIgnoreCase(segmento)).toList();
        }
        return kpis;
    }
}
