package com.esproject4.arenaufcg.Service;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.esproject4.arenaufcg.Model.TipoSeguimento;

/**
 * Contrato da T12 (UC11 Seguir) com a T13 (Notificações) e a T16 (Recomendação).
 * Implementado pelo SeguimentoService. Não mudar as assinaturas: a T13 e a T16 dependem delas.
 */
public interface ConsultaSeguidores {

    /** Ids dos usuários que seguem qualquer um dos alvos, sem repetir. Lista vazia devolve conjunto vazio. */
    Set<UUID> seguidores(TipoSeguimento tipo, Collection<UUID> alvoIds);

    /** Ids dos alvos daquele tipo que o usuário segue. */
    List<UUID> seguidosPor(UUID usuarioId, TipoSeguimento tipo);
}
