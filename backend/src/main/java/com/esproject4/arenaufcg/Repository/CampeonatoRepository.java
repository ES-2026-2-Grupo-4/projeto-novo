package com.esproject4.arenaufcg.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.StatusCampeonato;

import jakarta.persistence.LockModeType;

public interface CampeonatoRepository extends JpaRepository<Campeonato, UUID> {

    // Serializa alterações do elenco inclusive entre inscrições do mesmo
    // campeonato.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Campeonato c where c.id = (select i.campeonato.id from Inscricao i where i.id = :id)")
    Optional<Campeonato> bloquearPorInscricao(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Campeonato c where c.id = (select e.campeonatoId from AtletaElenco e where e.id = :id)")
    Optional<Campeonato> bloquearPorEntrada(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c FROM Campeonato c
            WHERE c.id = (
                SELECT p.campeonato.id FROM Partida p
                WHERE p.id = :partidaId
            )
            """)
    Optional<Campeonato> bloquearPorPartida(
            @Param("partidaId") UUID partidaId);

    @Query("""
                SELECT DISTINCT c FROM Campeonato c
                LEFT JOIN FETCH c.locais
                WHERE c.organizadorId = :organizadorId AND c.ativo = true
                ORDER BY c.criadoEm DESC
            """)
    List<Campeonato> findAllByOrganizadorIdAndAtivoTrueOrderByCriadoEmDesc(@Param("organizadorId") UUID organizadorId);

    @Query("""
                SELECT c FROM Campeonato c
                LEFT JOIN FETCH c.locais
                WHERE c.id = :id AND c.ativo = true
            """)
    Optional<Campeonato> findByIdAndAtivoTrue(@Param("id") UUID id);

    @Query("""
                SELECT DISTINCT c FROM Campeonato c
                LEFT JOIN FETCH c.locais
                WHERE c.status = :status AND c.ativo = true
                ORDER BY c.dataInicio ASC
            """)
    List<Campeonato> findAllByStatusAndAtivoTrueOrderByDataInicioAsc(@Param("status") StatusCampeonato status);

    @Query("""
                SELECT DISTINCT c FROM Campeonato c
                LEFT JOIN FETCH c.locais
                WHERE c.status = :status AND c.modalidade = :modalidade AND c.ativo = true
                ORDER BY c.dataInicio ASC
            """)
    List<Campeonato> findAllByStatusAndModalidadeAndAtivoTrueOrderByDataInicioAsc(
            @Param("status") StatusCampeonato status,
            @Param("modalidade") Modalidade modalidade);

    @Query("""
                SELECT DISTINCT c FROM Campeonato c
                LEFT JOIN FETCH c.locais
                WHERE c.status IN :statuses AND c.ativo = true
                ORDER BY c.dataInicio ASC
            """)
    List<Campeonato> findAllByStatusInAndAtivoTrueOrderByDataInicioAsc(
            @Param("statuses") Collection<StatusCampeonato> statuses);

}
