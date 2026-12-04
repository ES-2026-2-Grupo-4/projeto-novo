package com.esproject4.arenaufcg.Config;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.esproject4.arenaufcg.Model.Atleta;
import com.esproject4.arenaufcg.Model.AtletaElenco;
import com.esproject4.arenaufcg.Model.Campeonato;
import com.esproject4.arenaufcg.Model.FormatoDisputa;
import com.esproject4.arenaufcg.Model.Inscricao;
import com.esproject4.arenaufcg.Model.Local;
import com.esproject4.arenaufcg.Model.Modalidade;
import com.esproject4.arenaufcg.Model.Partida;
import com.esproject4.arenaufcg.Model.Posicao;
import com.esproject4.arenaufcg.Model.TipoLocal;
import com.esproject4.arenaufcg.Model.Time;
import com.esproject4.arenaufcg.Model.User;
import com.esproject4.arenaufcg.Model.UserRole;
import com.esproject4.arenaufcg.Model.ValueObjects.Email;
import com.esproject4.arenaufcg.Repository.AtletaElencoRepository;
import com.esproject4.arenaufcg.Repository.AtletaRepository;
import com.esproject4.arenaufcg.Repository.CampeonatoRepository;
import com.esproject4.arenaufcg.Repository.InscricaoRepository;
import com.esproject4.arenaufcg.Repository.LocalRepository;
import com.esproject4.arenaufcg.Repository.PartidaRepository;
import com.esproject4.arenaufcg.Repository.TimeRepository;
import com.esproject4.arenaufcg.Repository.UserRepository;
import com.esproject4.arenaufcg.Service.security.PasswordHasher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// Dados de teste da T08. Só rodam com o perfil dev:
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
    private final LocalRepository localRepository;
    private final CampeonatoRepository campeonatoRepository;
    private final TimeRepository timeRepository;
    private final InscricaoRepository inscricaoRepository;
    private final AtletaRepository atletaRepository;
    private final AtletaElencoRepository atletaElencoRepository;
    private final PartidaRepository partidaRepository;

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

        // Campeonato de futsal, do rascunho até EM_ANDAMENTO, pelos métodos da própria entidade.
        Local ginasio = localRepository.save(new Local("Ginásio da UFCG", "Campus Campina Grande", TipoLocal.GINASIO));
        Local quadra = localRepository.save(new Local("Quadra do CCT", "Campus Campina Grande", TipoLocal.QUADRA));

        Campeonato campeonato = new Campeonato("Copa Arena Dev - Futsal", "Dados de teste do perfil dev",
                Modalidade.FUTSAL, FormatoDisputa.PONTOS_CORRIDOS, null, 4,
                LocalDate.now().minusDays(7), LocalDate.now().plusDays(30), organizador.getId());
        campeonato.definirLocais(List.of(ginasio, quadra));
        campeonato.abrirInscricoes();
        campeonato = campeonatoRepository.save(campeonato);

        Time computacao = timeRepository.save(new Time("Computação FC", "CCFC", Modalidade.FUTSAL, dirigenteA.getId()));
        Time engenharia = timeRepository.save(new Time("Engenharia EC", "ENG", Modalidade.FUTSAL, dirigenteB.getId()));

        Inscricao inscricaoA = inscricaoAprovada(campeonato, computacao, organizador);
        Inscricao inscricaoB = inscricaoAprovada(campeonato, engenharia, organizador);

        campeonato.encerrarInscricoes();
        campeonato.iniciar();
        campeonato = campeonatoRepository.save(campeonato);

        elenco(inscricaoA, computacao, "CC");
        elenco(inscricaoB, engenharia, "ENG");

        // Partida futura: escalação aberta. Partida passada: escalação fechada e pública.
        Partida futura = new Partida(campeonato, computacao, engenharia, OffsetDateTime.now().plusDays(2), ginasio.getId());
        futura.definirArbitro(arbitro.getId());
        futura = partidaRepository.save(futura);

        Partida passada = new Partida(campeonato, engenharia, computacao, OffsetDateTime.now().minusDays(1), quadra.getId());
        passada.definirArbitro(arbitro.getId());
        passada = partidaRepository.save(passada);

        log.info("[dev] Dados de teste criados. Senha de todos: {}", SENHA);
        log.info("[dev] organizador@arena.dev | dirigente.cc@arena.dev (mandante) | dirigente.eng@arena.dev | arbitro@arena.dev");
        log.info("[dev] Partida futura:  {}", futura.getId());
        log.info("[dev] Partida passada: {}", passada.getId());
        log.info("[dev] Times: Computação FC {} | Engenharia EC {}", computacao.getId(), engenharia.getId());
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

    private void elenco(Inscricao inscricao, Time time, String prefixo) {
        for (int i = 0; i < POSICOES.size(); i++) {
            Posicao posicao = POSICOES.get(i);
            Atleta atleta = atletaRepository.save(new Atleta(time, "Atleta " + prefixo + " " + (i + 1), null,
                    LocalDate.now().minusYears(19 + i % 5), posicao));
            atletaElencoRepository.save(new AtletaElenco(inscricao, atleta, i + 1, posicao));
        }
    }
}
