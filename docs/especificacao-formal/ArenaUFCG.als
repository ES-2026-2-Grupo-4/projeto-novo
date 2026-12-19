module ArenaUFCG

-- Especificação formal do Arena UFCG (Projeto Novo, Grupo 4).
-- Os fatos (fact) descrevem a estrutura do domínio e as regras que o backend
-- garante; cada regra traz o RF e o código de erro que o backend devolve
-- quando ela seria violada. As asserções (assert) são verificadas com check.
-- Fora do modelo: súmula, pontuação, chaveamento, transições de status e o
-- cálculo da suspensão (o modelo só diz quem está suspenso em cada partida).

abstract sig Perfil {}
one sig ORGANIZADOR, DIRIGENTE, ARBITRO, ESPECTADOR extends Perfil {}
sig User { role: one Perfil }
sig Modalidade, Formato, Local {}

abstract sig StatusInscricao {}
one sig PENDENTE, APROVADA, REJEITADA extends StatusInscricao {}

sig Campeonato {
    modalidade: one Modalidade, formato: one Formato,
    inscricoes: set Inscricao, locais: set Local,
    maxTimes: one Int
}
sig Time {
    inscricoes: set Inscricao,
    atletas: set Atleta, staff: set MembroStaff
}
sig Inscricao {
    campeonato: one Campeonato,
    time: one Time, elenco: set AtletaElenco,
    status: one StatusInscricao
}
sig Atleta { time: one Time }
sig AtletaElenco {
    inscricao: one Inscricao, atleta: one Atleta,
    numero: one Int
}
sig MembroStaff { time: one Time }
sig Partida {
    campeonato: one Campeonato,
    mandante: one Time, visitante: one Time,
    escalacoes: set Escalacao
}
sig Escalacao {
    partida: one Partida,
    time: one Time, atletas: set AtletaEscalado
}
sig AtletaEscalado { atleta: one Atleta }

-- Suspensão já calculada (UC15): o atleta não pode atuar nestas partidas.
sig Suspensao { atleta: one Atleta, partidas: some Partida }

-- ---------- Funções auxiliares ----------

fun aprovadas[c: Campeonato]: set Inscricao {
    { i: c.inscricoes | i.status = APROVADA }
}

fun ativas[c: Campeonato]: set Inscricao {
    { i: c.inscricoes | i.status in PENDENTE + APROVADA }
}

fun suspensos[p: Partida]: set Atleta {
    { a: Atleta | some s: Suspensao | s.atleta = a and p in s.partidas }
}

-- Entrada do elenco que vale para o atleta escalado: a da inscrição aprovada
-- do time no campeonato da partida. O número da camisa vem dela, como no backend.
fun entradaNaPartida[e: Escalacao, ae: AtletaEscalado]: set AtletaElenco {
    { x: aprovadas[e.partida.campeonato].elenco |
        x.inscricao.time = e.time and x.atleta = ae.atleta }
}

-- ---------- Estrutura (já existia) ----------

fact InscricoesConsistentes {
    all i: Inscricao |
        i in i.campeonato.inscricoes and i in i.time.inscricoes
    all c: Campeonato, i: c.inscricoes | i.campeonato = c
    all t: Time, i: t.inscricoes | i.time = t
}

fact VinculosEquipe {
    all a: Atleta | a in a.time.atletas
    all t: Time, a: t.atletas | a.time = t
    all s: MembroStaff | s in s.time.staff
    all t: Time, s: t.staff | s.time = t
}

fact ElencoConsistente {
    all ae: AtletaElenco |
        ae in ae.inscricao.elenco and
        ae.atleta in ae.inscricao.time.atletas
    all i: Inscricao, ae: i.elenco | ae.inscricao = i
    all ae: AtletaElenco | ae.numero > 0
}

-- RF-41: os dois times de uma partida estão inscritos no campeonato dela.
fact PartidasConsistentes {
    all p: Partida |
        p.mandante != p.visitante and
        (some i: p.campeonato.inscricoes | i.time = p.mandante) and
        (some i: p.campeonato.inscricoes | i.time = p.visitante)
}

fact EscalacoesEstrutura {
    all e: Escalacao | e in e.partida.escalacoes
    all p: Partida, e: p.escalacoes | e.partida = p
    -- uma escalação por time em cada partida
    all disj e1, e2: Escalacao |
        not (e1.partida = e2.partida and e1.time = e2.time)
    -- cada atleta escalado pertence a uma só escalação e não se repete nela
    all ae: AtletaEscalado | one e: Escalacao | ae in e.atletas
    all e: Escalacao, disj x, y: e.atletas | x.atleta != y.atleta
}

-- ---------- Regras de negócio garantidas pelo backend ----------

-- RF-28 / INSCRICAO_ATIVA_EXISTENTE: no máximo uma inscrição ativa
-- (pendente ou aprovada) por time em cada campeonato.
fact UmaInscricaoAtivaPorTime {
    all c: Campeonato, disj i1, i2: ativas[c] | i1.time != i2.time
}

-- RF-19 e RF-21 / VAGAS_ESGOTADAS e MAX_TIMES_MENOR_QUE_VAGAS:
-- inscrições aprovadas nunca passam do máximo de times.
fact VagasRespeitadas {
    all c: Campeonato | #aprovadas[c] <= c.maxTimes
}

-- RF-32 / ATLETA_JA_NO_CAMPEONATO: o atleta está em um só elenco ativo
-- por campeonato. Só inscrições ativas têm elenco valendo.
fact AtletaEmUmElencoPorCampeonato {
    all c: Campeonato, disj x, y: ativas[c].elenco | x.atleta != y.atleta
}

-- RF-33 / NUMERO_EM_USO: número de camisa único dentro de um elenco.
fact NumeroUnicoNoElenco {
    all i: Inscricao, disj x, y: i.elenco | x.numero != y.numero
}

-- RF-27 / TIME_FORA_DA_PARTIDA: só os times da partida têm escalação.
fact EscalacaoDeTimeDaPartida {
    all e: Escalacao | e.time in e.partida.(mandante + visitante)
}

-- RF-27 / ATLETA_NAO_INSCRITO: o atleta escalado está no elenco da
-- inscrição aprovada do time no campeonato da partida.
fact EscalacaoSoComElencoAprovado {
    all e: Escalacao, ae: e.atletas |
        some i: aprovadas[e.partida.campeonato] |
            i.time = e.time and ae.atleta in i.elenco.atleta
}

-- RF-43 e RF-27 / ATLETA_INAPTO: atleta suspenso não é escalado.
fact SuspensoNaoEscalado {
    all e: Escalacao | no (e.atletas.atleta & suspensos[e.partida])
}

-- ---------- Asserções ----------

-- A1 (era o predicado EscalacaoInvalida): nenhum atleta fora do elenco
-- aprovado do time entra na escalação.
assert EscalacaoSoComElenco {
    all e: Escalacao, ae: e.atletas |
        some i: e.partida.campeonato.inscricoes |
            i.status = APROVADA and i.time = e.time and ae.atleta in i.elenco.atleta
}

-- A2: um atleta não aparece em dois elencos ativos do mesmo campeonato.
assert AtletaUmElenco {
    all c: Campeonato, a: Atleta | lone (ativas[c].elenco & atleta.a)
}

-- A3: dois atletas do mesmo elenco nunca têm o mesmo número.
assert NumeroUnico {
    all i: Inscricao, x, y: i.elenco | x.numero = y.numero implies x = y
}

-- A4: aprovadas <= máximo de times.
assert VagasNoLimite {
    all c: Campeonato | #{ i: c.inscricoes | i.status = APROVADA } <= c.maxTimes
}

-- A5: a escalação é de um dos dois times da partida, e esses times
-- estão inscritos no campeonato da partida.
assert TimesDaPartida {
    all e: Escalacao |
        e.time in e.partida.mandante + e.partida.visitante and
        some i: e.partida.campeonato.inscricoes | i.time = e.time
}

-- A6: nenhum atleta suspenso para uma partida está escalado nela.
assert SuspensoForaDaPartida {
    all s: Suspensao, p: s.partidas, e: p.escalacoes | s.atleta not in e.atletas.atleta
}

-- Propriedades derivadas (não são fatos; decorrem dos fatos acima).

-- A7: dentro de uma escalação, cada atleta tem um só número e não há
-- dois atletas com a mesma camisa.
assert CamisaUnicaNaPartida {
    all e: Escalacao, ae: e.atletas | one entradaNaPartida[e, ae]
    all e: Escalacao, disj x, y: e.atletas |
        no (entradaNaPartida[e, x].numero & entradaNaPartida[e, y].numero)
}

-- A8: um atleta nunca é escalado pelos dois times da mesma partida.
assert AtletaDeUmLadoSo {
    all p: Partida, disj e1, e2: p.escalacoes |
        no (e1.atletas.atleta & e2.atletas.atleta)
}

-- ---------- Comandos ----------

pred ExemploArena {
    some Campeonato and some Inscricao
    some Partida and some Escalacao and some AtletaEscalado
    some Suspensao
}

run ExemploArena for 3

check EscalacaoSoComElenco for 3
check AtletaUmElenco for 3
check NumeroUnico for 3
check VagasNoLimite for 3
check TimesDaPartida for 3
check SuspensoForaDaPartida for 3
check CamisaUnicaNaPartida for 3
check AtletaDeUmLadoSo for 3

check EscalacaoSoComElenco for 6 but 5 Int
check AtletaUmElenco for 6 but 5 Int
check NumeroUnico for 6 but 5 Int
check VagasNoLimite for 6 but 5 Int
check TimesDaPartida for 6 but 5 Int
check SuspensoForaDaPartida for 6 but 5 Int
