package com.esproject4.arenaufcg.Config;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.DTO.EventoPartidaDTO;
import com.esproject4.arenaufcg.DTO.RegistrarSumulaRequestDTO;
import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.AtletaElenco;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.Escalacao;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Local;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Parcial;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.TipoEventoPartida;
import com.esproject4.arenaufcg.Model.TipoLocal;
import com.esproject4.arenaufcg.Model.User;
import com.esproject4.arenaufcg.Model.UserRole;
import com.esproject4.arenaufcg.Model.ValueObjects.Email;
import com.esproject4.arenaufcg.Repository.AtletaElencoRepository;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.EscalacaoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.LocalRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;
import com.esproject4.arenaufcg.Repository.UserRepository;
import com.esproject4.arenaufcg.Service.SumulaService;
import com.esproject4.arenaufcg.Service.security.PasswordHasher;
import com.esproject4.arenaufcg.Service.security.TokenProvider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// Dados de teste da T08 + Súmulas. Só rodam com o perfil dev:
//   ./gradlew bootRun --args='--spring.profiles.active=dev'
// Todos os usuários têm a senha Arena123#
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DadosDesenvolvimento implements CommandLineRunner {

    private static final String SENHA = "Arena123#";

    // 10 atletas por time de futsal: 2 goleiros, 2 fixos, 4 alas e 2 pivôs.
    private static final List<Posicao> POSICOES = List.of(
            Posicao.GOLEIRO, Posicao.FIXO, Posicao.ALA, Posicao.ALA, Posicao.PIVO,
            Posicao.GOLEIRO, Posicao.FIXO, Posicao.ALA, Posicao.ALA, Posicao.PIVO);

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;
    private final LocalRepository localRepository;
    private final CampeonatoRepository campeonatoRepository;
    private final TimeRepository timeRepository;
    private final InscricaoRepository inscricaoRepository;
    private final AtletaRepository atletaRepository;
    private final AtletaElencoRepository atletaElencoRepository;
    private final PartidaRepository partidaRepository;
    private final EscalacaoRepository escalacaoRepository;
    private final SumulaService sumulaService;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByEmailAddress("organizador@arena.dev")) {
            log.info("[dev] Dados de teste já existem; nada a fazer.");
            return;
        }

        User organizador = usuario("Organizador Dev", "organizador@arena.dev", UserRole.ORGANIZADOR);
        User dirigenteA = usuario("Dirigente Computação", "dirigente.cc@arena.dev", UserRole.DIRIGENTE);
        User dirigenteB = usuario("Dirigente Engenharia", "dirigente.eng@arena.dev", UserRole.DIRIGENTE);
        User arbitro = usuario("Árbitro Dev", "arbitro@arena.dev", UserRole.ARBITRO);

        // Campeonato de futsal, do rascunho até EM_ANDAMENTO, pelos métodos da própria
        // entidade.
        Local ginasio = localRepository.save(new Local("Ginásio da UFCG", "Campus Campina Grande", TipoLocal.GINASIO));
        Local quadra = localRepository.save(new Local("Quadra do CCT", "Campus Campina Grande", TipoLocal.QUADRA));

        Campeonato campeonato = new Campeonato(
                "Copa Arena Dev - Futsal",
                "Dados de teste do perfil dev com partidas, escalações e súmulas",
                Modalidade.FUTSAL,
                FormatoDisputa.PONTOS_CORRIDOS,
                null,
                4,
                LocalDate.now().minusDays(7),
                LocalDate.now().plusDays(30),
                organizador.getId());
        campeonato.definirLocais(List.of(ginasio, quadra));
        campeonato.abrirInscricoes();
        campeonato = campeonatoRepository.save(campeonato);

        Time computacao = timeRepository.save(new Time("Computação FC", "CCFC", Modalidade.FUTSAL, dirigenteA.getId()));
        Time engenharia = timeRepository.save(new Time("Engenharia EC", "ENG", Modalidade.FUTSAL, dirigenteB.getId()));
        Time medicina = timeRepository.save(new Time("Medicina UFCG", "MED", Modalidade.FUTSAL, dirigenteA.getId()));
        Time direito = timeRepository.save(new Time("Direito CCJS", "DIR", Modalidade.FUTSAL, dirigenteB.getId()));

        Inscricao inscricaoA = inscricaoAprovada(campeonato, computacao, organizador);
        Inscricao inscricaoB = inscricaoAprovada(campeonato, engenharia, organizador);
        Inscricao inscricaoC = inscricaoAprovada(campeonato, medicina, organizador);
        Inscricao inscricaoD = inscricaoAprovada(campeonato, direito, organizador);

        campeonato.encerrarInscricoes();
        campeonato.iniciar();
        campeonato = campeonatoRepository.save(campeonato);

        List<Atleta> atletasCC = elenco(inscricaoA, computacao, "CC");
        List<Atleta> atletasENG = elenco(inscricaoB, engenharia, "ENG");
        List<Atleta> atletasMED = elenco(inscricaoC, medicina, "MED");
        List<Atleta> atletasDIR = elenco(inscricaoD, direito, "DIR");

        // 1. Partida Passada com SÚMULA ENCERRADA (Engenharia EC 3 x 2 Computação FC)
        Partida passadaEncerrada = new Partida(
                campeonato, engenharia, computacao, OffsetDateTime.now().minusDays(2), quadra.getId());
        passadaEncerrada.definirArbitro(arbitro.getId());
        passadaEncerrada = partidaRepository.save(passadaEncerrada);
        escalarTime(passadaEncerrada, engenharia, atletasENG);
        escalarTime(passadaEncerrada, computacao, atletasCC);

        // 2. Partida Recente com SÚMULA EM RASCUNHO (Medicina UFCG 1 x 1 Direito CCJS)
        Partida emAndamentoRascunho = new Partida(
                campeonato, medicina, direito, OffsetDateTime.now().minusHours(2), ginasio.getId());
        emAndamentoRascunho.definirArbitro(arbitro.getId());
        emAndamentoRascunho = partidaRepository.save(emAndamentoRascunho);
        escalarTime(emAndamentoRascunho, medicina, atletasMED);
        escalarTime(emAndamentoRascunho, direito, atletasDIR);

        // 3. Partida Futura com escalações já prontas (Computação FC x Engenharia EC)
        Partida futuraComEscalacao = new Partida(
                campeonato, computacao, engenharia, OffsetDateTime.now().plusDays(2), ginasio.getId());
        futuraComEscalacao.definirArbitro(arbitro.getId());
        futuraComEscalacao = partidaRepository.save(futuraComEscalacao);
        escalarTime(futuraComEscalacao, computacao, atletasCC);
        escalarTime(futuraComEscalacao, engenharia, atletasENG);

        // 4. Partida Futura sem escalação ainda (Direito CCJS x Computação FC)
        Partida futuraSemEscalacao = new Partida(
                campeonato, direito, computacao, OffsetDateTime.now().plusDays(5), quadra.getId());
        futuraSemEscalacao.definirArbitro(arbitro.getId());
        futuraSemEscalacao = partidaRepository.save(futuraSemEscalacao);

        // Token do árbitro para registrar as súmulas diretamente pelo SumulaService
        String arbitroAuthHeader = "Bearer " + tokenProvider.gerarToken(arbitro);

        // Preenche e ENCERRA a súmula da partida passada
        sumulaService.salvarRascunho(
                passadaEncerrada.getId(),
                new RegistrarSumulaRequestDTO(
                        3,
                        2,
                        List.of(new Parcial(1, 2, 1), new Parcial(2, 1, 1)),
                        "Partida disputada em excelente nível técnico. Sem incidentes graves.",
                        List.of(
                                new EventoPartidaDTO(TipoEventoPartida.GOL, 6, 1, 1, engenharia.getId(),
                                        atletasENG.get(4).getId(), atletasENG.get(2).getId(), "Chute cruzado no canto"),
                                new EventoPartidaDTO(TipoEventoPartida.GOL, 12, 1, 1, computacao.getId(),
                                        atletasCC.get(3).getId(), null, "Cobrança de falta"),
                                new EventoPartidaDTO(TipoEventoPartida.CARTAO_AMARELO, 15, 1, null, computacao.getId(),
                                        atletasCC.get(1).getId(), null, "Falta tática no contra-ataque"),
                                new EventoPartidaDTO(TipoEventoPartida.GOL, 19, 1, 1, engenharia.getId(),
                                        atletasENG.get(2).getId(), null, null),
                                new EventoPartidaDTO(TipoEventoPartida.SUBSTITUICAO, 25, 2, null, computacao.getId(),
                                        atletasCC.get(4).getId(), atletasCC.get(9).getId(), null),
                                new EventoPartidaDTO(TipoEventoPartida.GOL, 31, 2, 1, computacao.getId(),
                                        atletasCC.get(9).getId(), atletasCC.get(2).getId(),
                                        "Empate após entrada do pivô"),
                                new EventoPartidaDTO(TipoEventoPartida.GOL, 38, 2, 1, engenharia.getId(),
                                        atletasENG.get(4).getId(), atletasENG.get(3).getId(),
                                        "Gol da vitória nos minutos finais"))),
                arbitroAuthHeader);
        sumulaService.finalizar(passadaEncerrada.getId(), arbitroAuthHeader);

        // Preenche RASCUNHO da súmula em andamento (aguardando encerramento pelo
        // árbitro)
        sumulaService.salvarRascunho(
                emAndamentoRascunho.getId(),
                new RegistrarSumulaRequestDTO(
                        1,
                        1,
                        List.of(new Parcial(1, 1, 0), new Parcial(2, 0, 1)),
                        "Súmula em preenchimento — aguardando conferência final das substituições.",
                        List.of(
                                new EventoPartidaDTO(TipoEventoPartida.GOL, 9, 1, 1, medicina.getId(),
                                        atletasMED.get(4).getId(), atletasMED.get(2).getId(), null),
                                new EventoPartidaDTO(TipoEventoPartida.CARTAO_AMARELO, 17, 1, null, direito.getId(),
                                        atletasDIR.get(1).getId(), null, "Reclamação"),
                                new EventoPartidaDTO(TipoEventoPartida.GOL, 28, 2, 1, direito.getId(),
                                        atletasDIR.get(3).getId(), null, "Contra-ataque rápido"))),
                arbitroAuthHeader);

        log.info("[dev] Dados de teste criados. Senha de todos: {}", SENHA);
        log.info("[dev] organizador@arena.dev | dirigente.cc@arena.dev | dirigente.eng@arena.dev | arbitro@arena.dev");
        log.info("[dev] Partida encerrada (súmula fechada):   {}", passadaEncerrada.getId());
        log.info("[dev] Partida em rascunho (súmula aberta):   {}", emAndamentoRascunho.getId());
        log.info("[dev] Partida futura (pronta p/ súmula):     {}", futuraComEscalacao.getId());
        log.info("[dev] Partida futura (sem escalação):        {}", futuraSemEscalacao.getId());
    }

    private User usuario(String nome, String email, UserRole perfil) {
        User user = User.builder()
                .name(nome)
                .email(Email.of(email))
                .password(passwordHasher.hash(SENHA))
                .role(perfil)
                .acceptedTerms(true)
                .verified(true)
                .build();
        return userRepository.save(user);
    }

    private Inscricao inscricaoAprovada(Campeonato campeonato, Time time, User organizador) {
        Inscricao inscricao = new Inscricao(campeonato, time);
        campeonato.reservarVaga();
        inscricao.aprovar(organizador.getId());
        return inscricaoRepository.save(inscricao);
    }

    private List<Atleta> elenco(Inscricao inscricao, Time time, String prefixo) {
        List<Atleta> atletas = new ArrayList<>();
        for (int i = 0; i < POSICOES.size(); i++) {
            Posicao posicao = POSICOES.get(i);
            Atleta atleta = atletaRepository.save(new Atleta(
                    time,
                    "Atleta " + prefixo + " " + (i + 1),
                    null,
                    LocalDate.now().minusYears(19 + i % 5),
                    posicao));
            atletaElencoRepository.save(new AtletaElenco(inscricao, atleta, i + 1, posicao));
            atletas.add(atleta);
        }
        return atletas;
    }

    private void escalarTime(Partida partida, Time time, List<Atleta> atletas) {
        Escalacao escalacao = new Escalacao(partida, time);
        // A escalação exige um instante anterior ao horário da partida (exigirAberta)
        OffsetDateTime instanteEscalacao = partida.getDataHora().minusHours(1);

        // Relaciona 7 atletas (5 titulares + 2 reservas) para permitir gols, cartões e
        // substituições na súmula
        for (int i = 0; i < Math.min(7, atletas.size()); i++) {
            Atleta atleta = atletas.get(i);
            boolean titular = i < 5;
            escalacao.adicionarOuAlterarAtleta(
                    atleta.getId(),
                    i + 1,
                    atleta.getPosicaoPreferida().name(),
                    titular,
                    instanteEscalacao);
        }
        escalacaoRepository.save(escalacao);
    }
}