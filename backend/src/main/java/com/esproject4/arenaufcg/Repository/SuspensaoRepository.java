package com.esproject4.arenaufcg.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.Suspensao;

public interface SuspensaoRepository extends JpaRepository<Suspensao, UUID> {

    List<Suspensao> findByCampeonatoIdAndAtivaTrueOrderByCriadoEmDesc(UUID campeonatoId);

    // Suspensões ativas que atingem o atleta no campeonato: as dele e as do time dele.
    @Query("""
        select s from Suspensao s
        where s.campeonatoId = :campeonatoId
          and s.ativa = true
          and (s.atletaId = :atletaId or s.timeId = :timeId)
        """)
    List<Suspensao> findAtivasDoAtletaOuTime(@Param("campeonatoId") UUID campeonatoId,
                                             @Param("atletaId") UUID atletaId,
                                             @Param("timeId") UUID timeId);

    // Consultas da T15 sobre elenco e inscrições (tabelas da T05/T06), mantidas aqui para não
    // alterar os repositórios dessas tarefas.

    // O atleta está no elenco ativo de uma inscrição APROVADA do campeonato.
    @Query("""
        select count(e) > 0 from AtletaElenco e
        where e.campeonatoId = :campeonatoId
          and e.atleta.id = :atletaId
          and e.ativo = true
          and e.inscricao.status = com.esproject4.arenaufcg.Model.StatusInscricao.APROVADA
        """)
    boolean atletaNoElencoAprovado(@Param("campeonatoId") UUID campeonatoId, @Param("atletaId") UUID atletaId);

    // O time tem inscrição APROVADA no campeonato.
    @Query("""
        select count(i) > 0 from Inscricao i
        where i.campeonato.id = :campeonatoId
          and i.time.id = :timeId
          and i.status = com.esproject4.arenaufcg.Model.StatusInscricao.APROVADA
        """)
    boolean timeComInscricaoAprovada(@Param("campeonatoId") UUID campeonatoId, @Param("timeId") UUID timeId);

    // O usuário é dirigente de um time com inscrição APROVADA no campeonato.
    @Query("""
        select count(i) > 0 from Inscricao i
        where i.campeonato.id = :campeonatoId
          and i.time.dirigenteId = :usuarioId
          and i.status = com.esproject4.arenaufcg.Model.StatusInscricao.APROVADA
        """)
    boolean dirigenteComInscricaoAprovada(@Param("campeonatoId") UUID campeonatoId, @Param("usuarioId") UUID usuarioId);
}
