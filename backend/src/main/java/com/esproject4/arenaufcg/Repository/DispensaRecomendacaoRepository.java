package com.esproject4.arenaufcg.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.DispensaRecomendacao;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.TipoSeguimento;
import com.esproject4.arenaufcg.Service.recomendacao.Candidato;
import com.esproject4.arenaufcg.Service.recomendacao.Ligacao;

/**
 * Repositório da T16 (UC13 Recomendação): as dispensas e todas as consultas de leitura do motor.
 * As consultas leem as entidades da T04, T05, T06 e T12 sem mexer nos repositórios delas.
 * "Visível" = campeonato ativo e fora de RASCUNHO e FINALIZADO. Atleta só conta com ele e o time ativos.
 * Os Candidato trazem o total de seguidores (desempate do motor).
 */
public interface DispensaRecomendacaoRepository extends JpaRepository<DispensaRecomendacao, UUID> {

    // ---------- Dispensas (HU-23) ----------

    boolean existsByUsuarioIdAndTipoAndAlvoId(UUID usuarioId, TipoSeguimento tipo, UUID alvoId);

    @Query("select d.alvoId from DispensaRecomendacao d where d.usuarioId = :usuarioId and d.tipo = :tipo")
    List<UUID> findAlvoIdsDispensados(@Param("usuarioId") UUID usuarioId, @Param("tipo") TipoSeguimento tipo);

    // ---------- Ligações (inscrição APROVADA, atleta ↔ time) ----------

    // time → campeonato em que ele tem inscrição APROVADA.
    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Ligacao(i.time.id, i.campeonato.id)
            from Inscricao i
            where i.time.id in :timeIds
              and i.status = com.esproject4.arenaufcg.Model.StatusInscricao.APROVADA
            """)
    List<Ligacao> campeonatosComTimes(@Param("timeIds") Collection<UUID> timeIds);

    // campeonato → time com inscrição APROVADA nele.
    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Ligacao(i.campeonato.id, i.time.id)
            from Inscricao i
            where i.campeonato.id in :campeonatoIds
              and i.status = com.esproject4.arenaufcg.Model.StatusInscricao.APROVADA
            """)
    List<Ligacao> timesDosCampeonatos(@Param("campeonatoIds") Collection<UUID> campeonatoIds);

    // atleta → time dele.
    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Ligacao(a.id, a.time.id)
            from Atleta a
            where a.id in :atletaIds
            """)
    List<Ligacao> timesDosAtletas(@Param("atletaIds") Collection<UUID> atletaIds);

    // time → atleta ativo do time.
    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Ligacao(a.time.id, a.id)
            from Atleta a
            where a.time.id in :timeIds and a.ativo = true
            """)
    List<Ligacao> atletasAtivosDosTimes(@Param("timeIds") Collection<UUID> timeIds);

    // ---------- Campeonatos ----------

    // Campeonatos ativos pelos ids, em qualquer status: nome e modalidade do que o usuário segue.
    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Candidato(
                com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO, c.id, c.nome, c.modalidade, count(s))
            from Campeonato c
            left join Seguimento s
                on s.tipo = com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO and s.alvoId = c.id
            where c.id in :ids and c.ativo = true
            group by c.id, c.nome, c.modalidade
            """)
    List<Candidato> campeonatosAtivosPorIds(@Param("ids") Collection<UUID> ids);

    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Candidato(
                com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO, c.id, c.nome, c.modalidade, count(s))
            from Campeonato c
            left join Seguimento s
                on s.tipo = com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO and s.alvoId = c.id
            where c.id in :ids and c.ativo = true
              and c.status not in (com.esproject4.arenaufcg.Model.StatusCampeonato.RASCUNHO,
                                   com.esproject4.arenaufcg.Model.StatusCampeonato.FINALIZADO)
            group by c.id, c.nome, c.modalidade
            """)
    List<Candidato> campeonatosVisiveisPorIds(@Param("ids") Collection<UUID> ids);

    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Candidato(
                com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO, c.id, c.nome, c.modalidade, count(s))
            from Campeonato c
            left join Seguimento s
                on s.tipo = com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO and s.alvoId = c.id
            where c.modalidade in :modalidades and c.ativo = true
              and c.status not in (com.esproject4.arenaufcg.Model.StatusCampeonato.RASCUNHO,
                                   com.esproject4.arenaufcg.Model.StatusCampeonato.FINALIZADO)
            group by c.id, c.nome, c.modalidade
            """)
    List<Candidato> campeonatosVisiveisPorModalidade(@Param("modalidades") Collection<Modalidade> modalidades);

    // "Popular na Arena": mais seguidores primeiro, empate pelo nome. Use PageRequest.of(0, limite).
    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Candidato(
                com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO, c.id, c.nome, c.modalidade, count(s))
            from Campeonato c
            left join Seguimento s
                on s.tipo = com.esproject4.arenaufcg.Model.TipoSeguimento.CAMPEONATO and s.alvoId = c.id
            where c.ativo = true
              and c.status not in (com.esproject4.arenaufcg.Model.StatusCampeonato.RASCUNHO,
                                   com.esproject4.arenaufcg.Model.StatusCampeonato.FINALIZADO)
            group by c.id, c.nome, c.modalidade
            order by count(s) desc, c.nome asc
            """)
    List<Candidato> campeonatosMaisSeguidos(Pageable pagina);

    // ---------- Times ----------

    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Candidato(
                com.esproject4.arenaufcg.Model.TipoSeguimento.TIME, t.id, t.nome, t.modalidade, count(s))
            from Time t
            left join Seguimento s
                on s.tipo = com.esproject4.arenaufcg.Model.TipoSeguimento.TIME and s.alvoId = t.id
            where t.id in :ids and t.ativo = true
            group by t.id, t.nome, t.modalidade
            """)
    List<Candidato> timesAtivosPorIds(@Param("ids") Collection<UUID> ids);

    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Candidato(
                com.esproject4.arenaufcg.Model.TipoSeguimento.TIME, t.id, t.nome, t.modalidade, count(s))
            from Time t
            left join Seguimento s
                on s.tipo = com.esproject4.arenaufcg.Model.TipoSeguimento.TIME and s.alvoId = t.id
            where t.modalidade in :modalidades and t.ativo = true
            group by t.id, t.nome, t.modalidade
            """)
    List<Candidato> timesAtivosPorModalidade(@Param("modalidades") Collection<Modalidade> modalidades);

    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Candidato(
                com.esproject4.arenaufcg.Model.TipoSeguimento.TIME, t.id, t.nome, t.modalidade, count(s))
            from Time t
            left join Seguimento s
                on s.tipo = com.esproject4.arenaufcg.Model.TipoSeguimento.TIME and s.alvoId = t.id
            where t.ativo = true
            group by t.id, t.nome, t.modalidade
            order by count(s) desc, t.nome asc
            """)
    List<Candidato> timesMaisSeguidos(Pageable pagina);

    // ---------- Atletas (modalidade = a do time) ----------

    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Candidato(
                com.esproject4.arenaufcg.Model.TipoSeguimento.ATLETA, a.id, a.nome, t.modalidade, count(s))
            from Atleta a
            join a.time t
            left join Seguimento s
                on s.tipo = com.esproject4.arenaufcg.Model.TipoSeguimento.ATLETA and s.alvoId = a.id
            where a.id in :ids and a.ativo = true and t.ativo = true
            group by a.id, a.nome, t.modalidade
            """)
    List<Candidato> atletasAtivosPorIds(@Param("ids") Collection<UUID> ids);

    @Query("""
            select new com.esproject4.arenaufcg.Service.recomendacao.Candidato(
                com.esproject4.arenaufcg.Model.TipoSeguimento.ATLETA, a.id, a.nome, t.modalidade, count(s))
            from Atleta a
            join a.time t
            left join Seguimento s
                on s.tipo = com.esproject4.arenaufcg.Model.TipoSeguimento.ATLETA and s.alvoId = a.id
            where a.ativo = true and t.ativo = true
            group by a.id, a.nome, t.modalidade
            order by count(s) desc, a.nome asc
            """)
    List<Candidato> atletasMaisSeguidos(Pageable pagina);
}
