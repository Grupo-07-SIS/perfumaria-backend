package com.perfumaria.service;

import java.time.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service @ConditionalOnProperty(name = "recuperacao.purge-enabled", havingValue = "true")
public class RecuperacaoPurgeService {
    private final JdbcTemplate jdbc;
    private final RateLimitService limites;
    private final Clock clock;
    private final Duration retencao;
        private final TransactionTemplate transacao;
    public RecuperacaoPurgeService(JdbcTemplate jdbc, RateLimitService limites, Clock clock,
            PlatformTransactionManager manager,
            @Value("${recuperacao.purge-retencao:P1D}") Duration retencao) {
        if (retencao.isNegative() || retencao.isZero()) throw new IllegalArgumentException("Retenção deve ser positiva");
        this.jdbc = jdbc; this.limites = limites; this.clock = clock; this.retencao = retencao;
        this.transacao = new TransactionTemplate(manager);
    }
    @Scheduled(fixedDelayString = "${recuperacao.purge-intervalo-ms:3600000}")
    public void purge() {
        Instant antes = clock.instant().minus(retencao);
        // Transações distintas: purge nunca segura simultaneamente locks de tokens e mutex.
        transacao.executeWithoutResult(status -> jdbc.update("DELETE FROM RecuperacaoSenha WHERE expiraEm < ?", LocalDateTime.ofInstant(antes, ZoneOffset.UTC)));
        transacao.executeWithoutResult(status -> limites.purge(antes));
    }
}