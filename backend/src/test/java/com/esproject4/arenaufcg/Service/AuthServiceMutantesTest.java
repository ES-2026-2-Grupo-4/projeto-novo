package com.esproject4.arenaufcg.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.esproject4.arenaufcg.DTO.auth.RegisterRequestDTO;
import com.esproject4.arenaufcg.Exception.RegraNegocioException;
import com.esproject4.arenaufcg.Model.User;
import com.esproject4.arenaufcg.Model.UserRole;
import com.esproject4.arenaufcg.Model.ValueObjects.Email;
import com.esproject4.arenaufcg.Repository.UserRepository;
import com.esproject4.arenaufcg.Service.security.NotificacaoService;
import com.esproject4.arenaufcg.Service.security.PasswordHasher;
import com.esproject4.arenaufcg.Service.security.TokenClaims;
import com.esproject4.arenaufcg.Service.security.TokenProvider;

// Testes que matam os mutantes sobreviventes do AuthService (grupos A e B do relatório de mutação).
// Conferem o que o AuthServiceTest não conferia: usuário inativo, tokens e códigos gerados
// e a limpeza da validade dos tokens depois do uso.
@ExtendWith(MockitoExtension.class)
class AuthServiceMutantesTest {

    private static final String EMAIL = "maria@exemplo.com";

    @Mock private UserRepository userRepository;
    @Mock private PasswordHasher passwordHasher;
    @Mock private TokenProvider tokenProvider;
    @Mock private NotificacaoService notificacaoService;

    @InjectMocks private AuthService authService;

    private static User usuario(boolean ativo, boolean verificado) {
        return User.builder()
                .id(UUID.randomUUID())
                .name("Maria Souza")
                .email(Email.of(EMAIL))
                .password("hash-antigo")
                .role(UserRole.ORGANIZADOR)
                .verified(verificado)
                .active(ativo)
                .acceptedTerms(true)
                .createdAt(OffsetDateTime.now())
                .build();
    }

    private static String sha256(String valor) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    }

    // Mata AuthService:184 (filtro de usuário ativo trocado por "sempre true").
    @Test
    void sessaoDeUsuarioDesativadoDeveSerRecusada() {
        User desativado = usuario(false, true);
        when(tokenProvider.validarToken("token-valido"))
                .thenReturn(new TokenClaims(desativado.getId(), EMAIL, UserRole.ORGANIZADOR));
        when(userRepository.findById(desativado.getId())).thenReturn(Optional.of(desativado));

        RegraNegocioException ex = assertThrows(RegraNegocioException.class,
                () -> authService.getSessionUser("Bearer token-valido"));

        assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(ex.getCodigo()).isEqualTo("TOKEN_INVALIDO");
    }

    // Mata AuthService:229 (sem nextBytes), :230 (token vazio) e :237 (sha256 vazio).
    @Test
    void recuperacaoDeSenhaDeveGerarTokensAleatoriosESalvarSoOHash() throws Exception {
        User user = usuario(true, true);
        when(userRepository.findByEmailAddress(EMAIL)).thenReturn(Optional.of(user));

        authService.forgotPassword(EMAIL);
        String hashDoPrimeiro = user.getResetPasswordToken();
        authService.forgotPassword(EMAIL);

        ArgumentCaptor<String> tokens = ArgumentCaptor.forClass(String.class);
        verify(notificacaoService, times(2)).enviarRecuperacaoDeSenha(eq(EMAIL), tokens.capture());
        List<String> enviados = tokens.getAllValues();

        // 32 bytes em Base64 URL sem padding = 43 caracteres.
        assertThat(enviados.get(0)).matches("[A-Za-z0-9_-]{43}");
        assertThat(enviados.get(1)).matches("[A-Za-z0-9_-]{43}");
        assertThat(enviados.get(0)).isNotEqualTo(enviados.get(1));

        // No banco fica o SHA-256 do token enviado, nunca o token.
        assertThat(hashDoPrimeiro).isEqualTo(sha256(enviados.get(0)));
        assertThat(user.getResetPasswordToken()).isEqualTo(sha256(enviados.get(1)));
        assertThat(user.getResetPasswordTokenExpiresIn()).isAfter(OffsetDateTime.now());
    }

    // Mata AuthService:224 (código de verificação vazio).
    @Test
    void cadastroDeveEnviarCodigoDeVerificacaoDeSeisDigitos() {
        when(userRepository.existsByEmailAddress(EMAIL)).thenReturn(false);
        when(passwordHasher.hash("Senha123")).thenReturn("hash");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(UUID.randomUUID());
            u.setCreatedAt(OffsetDateTime.now());
            return u;
        });
        when(tokenProvider.gerarToken(any(User.class))).thenReturn("jwt");

        authService.register(new RegisterRequestDTO("Maria Souza", EMAIL, "Senha123", "Senha123",
                UserRole.ORGANIZADOR, true));

        ArgumentCaptor<String> codigo = ArgumentCaptor.forClass(String.class);
        verify(notificacaoService).enviarCodigoVerificacao(eq(EMAIL), codigo.capture());
        assertThat(codigo.getValue()).matches("\\d{6}");

        ArgumentCaptor<User> salvo = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(salvo.capture());
        assertThat(salvo.getValue().getVerifyToken()).isEqualTo(codigo.getValue());
    }

    // Mata AuthService:133 (a validade do código não era apagada depois da verificação).
    @Test
    void verificacaoDeveApagarCodigoEValidade() {
        User user = usuario(true, false);
        user.setVerifyToken("123456");
        user.setVerifyTokenExpiresIn(OffsetDateTime.now().plusHours(1));
        when(userRepository.findByEmailAddress(EMAIL)).thenReturn(Optional.of(user));

        authService.verifyAccount("123456", EMAIL);

        assertThat(user.getVerified()).isTrue();
        assertThat(user.getVerifyToken()).isNull();
        assertThat(user.getVerifyTokenExpiresIn()).isNull();
        verify(userRepository).save(user);
    }

    // Mata AuthService:172 (a validade do token de redefinição não era apagada depois do uso).
    @Test
    void redefinicaoDeveTrocarSenhaEApagarTokenEValidade() throws Exception {
        User user = usuario(true, true);
        user.setResetPasswordToken(sha256("token-de-email"));
        user.setResetPasswordTokenExpiresIn(OffsetDateTime.now().plusMinutes(10));
        when(userRepository.findByResetPasswordToken(sha256("token-de-email"))).thenReturn(Optional.of(user));
        when(passwordHasher.hash("NovaSenha1")).thenReturn("hash-novo");

        authService.resetPassword("NovaSenha1", "NovaSenha1", "token-de-email");

        assertThat(user.getPassword()).isEqualTo("hash-novo");
        assertThat(user.getResetPasswordToken()).isNull();
        assertThat(user.getResetPasswordTokenExpiresIn()).isNull();
        verify(userRepository).save(user);
    }
}
