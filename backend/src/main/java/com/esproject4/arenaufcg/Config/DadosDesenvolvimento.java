package com.esproject4.arenaufcg.Config;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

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

// Dados completos de demonstração para o perfil dev:
//   ./gradlew bootRun --args='--spring.profiles.active=dev'
// Todos os usuários têm a senha: Arena123#
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DadosDesenvolvimento implements CommandLineRunner {

        private static final String SENHA = "Arena123#";

        private static final List<Posicao> POSICOES_FUTSAL = List.of(
                        Posicao.GOLEIRO, Posicao.FIXO, Posicao.ALA, Posicao.ALA, Posicao.PIVO,
                        Posicao.GOLEIRO, Posicao.FIXO, Posicao.ALA, Posicao.ALA, Posicao.PIVO);

        private static final List<Posicao> POSICOES_VOLEI = List.of(
                        Posicao.LEVANTADOR, Posicao.PONTEIRO, Posicao.PONTEIRO,
                        Posicao.CENTRAL, Posicao.OPOSTO, Posicao.LIBERO,
                        Posicao.LEVANTADOR, Posicao.PONTEIRO);

        private static final List<Posicao> POSICOES_FUTEBOL = List.of(
                        Posicao.GOLEIRO, Posicao.ZAGUEIRO, Posicao.ZAGUEIRO, Posicao.LATERAL, Posicao.LATERAL,
                        Posicao.VOLANTE, Posicao.MEIA, Posicao.MEIA, Posicao.ATACANTE, Posicao.ATACANTE,
                        Posicao.ATACANTE);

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

                // =====================================================================
                // 1. USUÁRIOS (Todos os perfis do sistema)
                // =====================================================================
                User organizador = usuario("Organizador Geral UFCG", "organizador@arena.dev", UserRole.ORGANIZADOR);
                User dirigenteCC = usuario("Dirigente Computação", "dirigente.cc@arena.dev", UserRole.DIRIGENTE);
                User dirigenteENG = usuario("Dirigente Engenharia", "dirigente.eng@arena.dev", UserRole.DIRIGENTE);
                User dirigenteSaude = usuario("Dirigente Centro de Saúde", "dirigente.saude@arena.dev",
                                UserRole.DIRIGENTE);
                User arbitro1 = usuario("Árbitro Principal", "arbitro@arena.dev", UserRole.ARBITRO);
                User arbitro2 = usuario("Árbitro Auxiliar", "arbitro2@arena.dev", UserRole.ARBITRO);
                usuario("Torcedor UFCG", "torcedor@arena.dev", UserRole.ESPECTADOR);

                // =====================================================================
                // 2. LOCAIS ESPORTIVOS
                // =====================================================================
                Local ginasio = localRepository.save(new Local("Ginásio Poliesportivo da UFCG",
                                "Campus Campina Grande - Setor Esportivo", TipoLocal.GINASIO));
                Local quadraCCT = localRepository.save(new Local("Quadra Coberta do CCT",
                                "Campus Campina Grande - Bloco CN", TipoLocal.QUADRA));
                Local campoPrincipal = localRepository.save(
                                new Local("Campo Oficial UFCG", "Campus Campina Grande - Área Sul", TipoLocal.CAMPO));

                // =====================================================================
                // 3. CAMPEONATO 1: FUTSAL - EM ANDAMENTO (Pontos Corridos)
                // Demonstra: Classificação, Súmula Encerrada, Súmula Rascunho, Escalações
                // =====================================================================
                Campeonato copaFutsal = new Campeonato(
                                "Copa Arena UFCG - Futsal",
                                "Torneio intercursos de futsal masculino com pontos corridos, súmulas digitais e estatísticas.",
                                Modalidade.FUTSAL,
                                FormatoDisputa.PONTOS_CORRIDOS,
                                null,
                                4,
                                LocalDate.now().minusDays(10),
                                LocalDate.now().plusDays(25),
                                organizador.getId());
                copaFutsal.definirLocais(List.of(ginasio, quadraCCT));
                copaFutsal.abrirInscricoes();
                copaFutsal = campeonatoRepository.save(copaFutsal);

                Time computacao = timeRepository
                                .save(new Time("Computação FC", "CCFC", Modalidade.FUTSAL, dirigenteCC.getId()));
                Time engenharia = timeRepository.save(
                                new Time("Engenharia Elétrica EC", "EEEC", Modalidade.FUTSAL, dirigenteENG.getId()));
                Time medicina = timeRepository
                                .save(new Time("Medicina UFCG", "MED", Modalidade.FUTSAL, dirigenteSaude.getId()));
                Time direito = timeRepository
                                .save(new Time("Direito CCJS", "DIR", Modalidade.FUTSAL, dirigenteCC.getId()));

                Inscricao inscCC = inscricaoAprovada(copaFutsal, computacao, organizador);
                Inscricao inscENG = inscricaoAprovada(copaFutsal, engenharia, organizador);
                Inscricao inscMED = inscricaoAprovada(copaFutsal, medicina, organizador);
                Inscricao inscDIR = inscricaoAprovada(copaFutsal, direito, organizador);

                copaFutsal.encerrarInscricoes();
                copaFutsal.iniciar();
                copaFutsal = campeonatoRepository.save(copaFutsal);

                List<Atleta> atletasCC = elenco(inscCC, computacao, "CC", POSICOES_FUTSAL);
                List<Atleta> atletasENG = elenco(inscENG, engenharia, "ENG", POSICOES_FUTSAL);
                List<Atleta> atletasMED = elenco(inscMED, medicina, "MED", POSICOES_FUTSAL);
                List<Atleta> atletasDIR = elenco(inscDIR, direito, "DIR", POSICOES_FUTSAL);

                // Partida 1.1: Encerrada com súmula finalizada (Engenharia 3 x 2 Computação)
                Partida futsalEncerrada = new Partida(
                                copaFutsal, engenharia, computacao, OffsetDateTime.now().minusDays(3),
                                quadraCCT.getId());
                futsalEncerrada.definirArbitro(arbitro1.getId());
                futsalEncerrada = partidaRepository.save(futsalEncerrada);
                escalarTime(futsalEncerrada, engenharia, atletasENG, 5);
                escalarTime(futsalEncerrada, computacao, atletasCC, 5);

                // Partida 1.2: Recente com súmula em rascunho (Medicina 1 x 1 Direito)
                Partida futsalRascunho = new Partida(
                                copaFutsal, medicina, direito, OffsetDateTime.now().minusHours(2), ginasio.getId());
                futsalRascunho.definirArbitro(arbitro1.getId());
                futsalRascunho = partidaRepository.save(futsalRascunho);
                escalarTime(futsalRascunho, medicina, atletasMED, 5);
                escalarTime(futsalRascunho, direito, atletasDIR, 5);

                // Partida 1.3: Futura com escalações já enviadas pelos dirigentes
                Partida futsalFuturaEscalada = new Partida(
                                copaFutsal, computacao, medicina, OffsetDateTime.now().plusDays(2), ginasio.getId());
                futsalFuturaEscalada.definirArbitro(arbitro2.getId());
                futsalFuturaEscalada = partidaRepository.save(futsalFuturaEscalada);
                escalarTime(futsalFuturaEscalada, computacao, atletasCC, 5);
                escalarTime(futsalFuturaEscalada, medicina, atletasMED, 5);

                // Partida 1.4: Futura aguardando escalação
                Partida futsalFuturaAberta = new Partida(
                                copaFutsal, direito, engenharia, OffsetDateTime.now().plusDays(4), quadraCCT.getId());
                futsalFuturaAberta.definirArbitro(arbitro1.getId());
                futsalFuturaAberta = partidaRepository.save(futsalFuturaAberta);

                String arbitro1Header = "Bearer " + tokenProvider.gerarToken(arbitro1);

                // Súmula 1.1 (Encerrada)
                sumulaService.salvarRascunho(
                                futsalEncerrada.getId(),
                                new RegistrarSumulaRequestDTO(
                                                3,
                                                2,
                                                List.of(new Parcial(1, 2, 1), new Parcial(2, 1, 1)),
                                                "Partida de abertura com ginásio lotado e excelente nível técnico.",
                                                List.of(
                                                                new EventoPartidaDTO(TipoEventoPartida.GOL, 6, 1, 1,
                                                                                engenharia.getId(),
                                                                                atletasENG.get(4).getId(),
                                                                                atletasENG.get(2).getId(),
                                                                                "Chute cruzado no canto"),
                                                                new EventoPartidaDTO(TipoEventoPartida.GOL, 12, 1, 1,
                                                                                computacao.getId(),
                                                                                atletasCC.get(3).getId(), null,
                                                                                "Cobrança de falta frontal"),
                                                                new EventoPartidaDTO(TipoEventoPartida.CARTAO_AMARELO,
                                                                                15, 1, null, computacao.getId(),
                                                                                atletasCC.get(1).getId(), null,
                                                                                "Falta tática no contra-ataque"),
                                                                new EventoPartidaDTO(TipoEventoPartida.GOL, 19, 1, 1,
                                                                                engenharia.getId(),
                                                                                atletasENG.get(2).getId(), null,
                                                                                "Finalização na segunda trave"),
                                                                new EventoPartidaDTO(TipoEventoPartida.SUBSTITUICAO, 25,
                                                                                2, null, computacao.getId(),
                                                                                atletasCC.get(4).getId(),
                                                                                atletasCC.get(6).getId(), null),
                                                                new EventoPartidaDTO(TipoEventoPartida.GOL, 31, 2, 1,
                                                                                computacao.getId(),
                                                                                atletasCC.get(6).getId(),
                                                                                atletasCC.get(2).getId(),
                                                                                "Empate após jogada ensaiada"),
                                                                new EventoPartidaDTO(TipoEventoPartida.GOL, 38, 2, 1,
                                                                                engenharia.getId(),
                                                                                atletasENG.get(4).getId(),
                                                                                atletasENG.get(3).getId(),
                                                                                "Gol da vitória no minuto final"))),
                                arbitro1Header);
                sumulaService.finalizar(futsalEncerrada.getId(), arbitro1Header);

                // Súmula 1.2 (Rascunho em andamento)
                sumulaService.salvarRascunho(
                                futsalRascunho.getId(),
                                new RegistrarSumulaRequestDTO(
                                                1,
                                                1,
                                                List.of(new Parcial(1, 1, 0), new Parcial(2, 0, 1)),
                                                "Súmula em preenchimento — aguardando conferência final da mesa.",
                                                List.of(
                                                                new EventoPartidaDTO(TipoEventoPartida.GOL, 9, 1, 1,
                                                                                medicina.getId(),
                                                                                atletasMED.get(4).getId(),
                                                                                atletasMED.get(2).getId(), null),
                                                                new EventoPartidaDTO(TipoEventoPartida.CARTAO_AMARELO,
                                                                                17, 1, null, direito.getId(),
                                                                                atletasDIR.get(1).getId(), null,
                                                                                "Reclamação com a arbitragem"),
                                                                new EventoPartidaDTO(TipoEventoPartida.GOL, 28, 2, 1,
                                                                                direito.getId(),
                                                                                atletasDIR.get(3).getId(), null,
                                                                                "Contra-ataque rápido"))),
                                arbitro1Header);

                // =====================================================================
                // 4. CAMPEONATO 2: VÔLEI - INSCRIÇÕES ABERTAS (Mata-Mata)
                // Demonstra: Fluxo de inscrição de times pelo dirigente e aprovação pelo
                // organizador
                // =====================================================================
                Campeonato torneioVolei = new Campeonato(
                                "Torneio Aberto de Vôlei UFCG",
                                "Competição eliminatória de voleibol misto. Inscrições abertas para todas as atléticas.",
                                Modalidade.VOLEI,
                                FormatoDisputa.MATA_MATA,
                                null,
                                8,
                                LocalDate.now().plusDays(10),
                                LocalDate.now().plusDays(40),
                                organizador.getId());
                torneioVolei.definirLocais(List.of(ginasio));
                torneioVolei.abrirInscricoes();
                torneioVolei = campeonatoRepository.save(torneioVolei);

                Time voleiCC = timeRepository
                                .save(new Time("Vôlei Computação", "VCC", Modalidade.VOLEI, dirigenteCC.getId()));
                Time voleiEng = timeRepository
                                .save(new Time("Vôlei Engenharia", "VENG", Modalidade.VOLEI, dirigenteENG.getId()));
                Time voleiSaude = timeRepository
                                .save(new Time("Vôlei Saúde", "VSAU", Modalidade.VOLEI, dirigenteSaude.getId()));

                // 1 inscrição já aprovada, 2 pendentes para o organizador aprovar na demo
                Inscricao inscVoleiCC = inscricaoAprovada(torneioVolei, voleiCC, organizador);
                Inscricao inscVoleiEng = inscricaoPendente(torneioVolei, voleiEng);
                Inscricao inscVoleiSaude = inscricaoPendente(torneioVolei, voleiSaude);

                elenco(inscVoleiCC, voleiCC, "VCC", POSICOES_VOLEI);
                elenco(inscVoleiEng, voleiEng, "VENG", POSICOES_VOLEI);
                elenco(inscVoleiSaude, voleiSaude, "VSAU", POSICOES_VOLEI);

                // =====================================================================
                // 5. CAMPEONATO 3: BASQUETE - RASCUNHO (Fase de Grupos + Mata-Mata)
                // Demonstra: Campeonato em preparação antes de abrir inscrições
                // =====================================================================
                Campeonato ligaBasquete = new Campeonato(
                                "Liga Universitária de Basquete 2026",
                                "Campeonato semestral com fase de grupos e playoffs no Ginásio Poliesportivo.",
                                Modalidade.BASQUETE,
                                FormatoDisputa.FASE_DE_GRUPOS,
                                2,
                                8,
                                LocalDate.now().plusDays(20),
                                LocalDate.now().plusDays(60),
                                organizador.getId());
                ligaBasquete.definirLocais(List.of(ginasio));
                campeonatoRepository.save(ligaBasquete);

                // =====================================================================
                // 6. CAMPEONATO 4: FUTEBOL DE CAMPO - ENCERRADO
                // Demonstra: Histórico de campeonato concluído com partida finalizada
                // =====================================================================
                Campeonato copaCampo = new Campeonato(
                                "Supercopa de Futebol de Campo UFCG",
                                "Edição especial de abertura do semestre no Campo Oficial.",
                                Modalidade.FUTEBOL,
                                FormatoDisputa.MATA_MATA,
                                null,
                                2,
                                LocalDate.now().minusDays(30),
                                LocalDate.now().minusDays(5),
                                organizador.getId());
                copaCampo.definirLocais(List.of(campoPrincipal));
                copaCampo.abrirInscricoes();
                copaCampo = campeonatoRepository.save(copaCampo);

                Time campoCC = timeRepository
                                .save(new Time("Seleção CCT Futebol", "SCCT", Modalidade.FUTEBOL, dirigenteCC.getId()));
                Time campoSaude = timeRepository.save(
                                new Time("Atlética Saúde FC", "ASFC", Modalidade.FUTEBOL, dirigenteSaude.getId()));

                Inscricao inscCampoCC = inscricaoAprovada(copaCampo, campoCC, organizador);
                Inscricao inscCampoSaude = inscricaoAprovada(copaCampo, campoSaude, organizador);

                copaCampo.encerrarInscricoes();
                copaCampo.iniciar();
                copaCampo = campeonatoRepository.save(copaCampo);

                List<Atleta> atletasCampoCC = elenco(inscCampoCC, campoCC, "SCCT", POSICOES_FUTEBOL);
                List<Atleta> atletasCampoSaude = elenco(inscCampoSaude, campoSaude, "ASFC", POSICOES_FUTEBOL);

                Partida finalCampo = new Partida(
                                copaCampo, campoCC, campoSaude, OffsetDateTime.now().minusDays(6),
                                campoPrincipal.getId());
                finalCampo.definirArbitro(arbitro2.getId());
                finalCampo = partidaRepository.save(finalCampo);
                escalarTime(finalCampo, campoCC, atletasCampoCC, 11);
                escalarTime(finalCampo, campoSaude, atletasCampoSaude, 11);

                String arbitro2Header = "Bearer " + tokenProvider.gerarToken(arbitro2);
                sumulaService.salvarRascunho(
                                finalCampo.getId(),
                                new RegistrarSumulaRequestDTO(
                                                2,
                                                0,
                                                List.of(new Parcial(1, 1, 0), new Parcial(2, 1, 0)),
                                                "Final disputada sob chuva leve, excelente comportamento das equipes.",
                                                List.of(
                                                                new EventoPartidaDTO(TipoEventoPartida.GOL, 22, 1, 1,
                                                                                campoCC.getId(),
                                                                                atletasCampoCC.get(9).getId(),
                                                                                atletasCampoCC.get(6).getId(),
                                                                                "Cabeceio após escanteio"),
                                                                new EventoPartidaDTO(TipoEventoPartida.GOL, 78, 2, 1,
                                                                                campoCC.getId(),
                                                                                atletasCampoCC.get(10).getId(), null,
                                                                                "Chute de fora da área"))),
                                arbitro2Header);
                sumulaService.finalizar(finalCampo.getId(), arbitro2Header);

                copaCampo.encerrarInscricoes();
                campeonatoRepository.save(copaCampo);

                log.info("=================================================================");
                log.info("[dev] Banco povoado com sucesso! Senha padrão: {}", SENHA);
                log.info("[dev] Organizador: organizador@arena.dev");
                log.info("[dev] Dirigentes:  dirigente.cc@arena.dev | dirigente.eng@arena.dev | dirigente.saude@arena.dev");
                log.info("[dev] Árbitros:    arbitro@arena.dev | arbitro2@arena.dev");
                log.info("[dev] Torcedor:    torcedor@arena.dev");
                log.info("=================================================================");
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

        private Inscricao inscricaoPendente(Campeonato campeonato, Time time) {
                Inscricao inscricao = new Inscricao(campeonato, time);
                campeonato.reservarVaga();
                return inscricaoRepository.save(inscricao);
        }

        private List<Atleta> elenco(Inscricao inscricao, Time time, String prefixo, List<Posicao> posicoes) {
                List<Atleta> atletas = new ArrayList<>();
                for (int i = 0; i < posicoes.size(); i++) {
                        Posicao posicao = posicoes.get(i);
                        Atleta atleta = atletaRepository.save(new Atleta(
                                        time,
                                        "Atleta " + prefixo + " " + (i + 1),
                                        null,
                                        LocalDate.now().minusYears(19 + (i % 6)),
                                        posicao));
                        atletaElencoRepository.save(new AtletaElenco(inscricao, atleta, i + 1, posicao));
                        atletas.add(atleta);
                }
                return atletas;
        }

        private void escalarTime(Partida partida, Time time, List<Atleta> atletas, int qtdTitulares) {
                Escalacao escalacao = new Escalacao(partida, time);
                OffsetDateTime instanteEscalacao = partida.getDataHora().minusHours(1);

                int limite = Math.min(qtdTitulares + 2, atletas.size());
                for (int i = 0; i < limite; i++) {
                        Atleta atleta = atletas.get(i);
                        boolean titular = i < qtdTitulares;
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