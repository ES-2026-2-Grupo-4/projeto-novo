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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i.campeonato FROM Inscricao i WHERE i.id = :inscricaoId")
    Optional<Campeonato> bloquearPorInscricao(@Param("inscricaoId") UUID inscricaoId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ae.inscricao.campeonato FROM AtletaElenco ae WHERE ae.id = :entradaId")
    Optional<Campeonato> bloquearPorEntrada(@Param("entradaId") UUID entradaId);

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