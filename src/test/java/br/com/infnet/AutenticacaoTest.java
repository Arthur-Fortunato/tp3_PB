package br.com.infnet;

import br.com.infnet.pages.AutenticationPage;
import br.com.infnet.pages.HomePage;

import br.com.infnet.pages.SignupPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class AutenticacaoTest extends BaseTest {

    @Test
    @DisplayName("O login inválido deve exibir mensagem de erro")
    void deveExibirErroLoginInvalido() {

        HomePage home = new HomePage(driver);
        AutenticationPage autenticacao = home.clicarNoLinkSignup();

        autenticacao.preencherLogin("email_invalido@teste.com", "senhaQComCrtzTáErrada");

        assertTrue(autenticacao.erroVisivel());
    }


    @ParameterizedTest
    @CsvSource({
            "'', ''",
            "'aeiou', '123'",
            "'teste@teste.com', ''",
            "'', '123'"
    })
    @DisplayName("Os logins devem sempre falhar (parametrizado)")
    void loginInvalidoParametrizado(String email, String senha) {
        HomePage home = new HomePage(driver);
        AutenticationPage autenticacao = home.clicarNoLinkSignup();

        autenticacao.preencherLogin(email, senha);

        if (email.isBlank()) {
            assertFalse(autenticacao.getMensagemValidacaoLoginEmail().isBlank());
            return;
        }
        if (senha.isBlank()) {
            assertFalse(autenticacao.getMensagemValidacaoLoginSenha().isBlank());
            return;
        }

        assertTrue(autenticacao.erroVisivel());
    }

    @Test
    @DisplayName("Deve criar uma conta com sucesso")
    void deveCriarContaComSucesso() {
        HomePage home = new HomePage(driver);
        AutenticationPage autenticacao = home.clicarNoLinkSignup();

        String email = "arthur" + UUID.randomUUID() + "@teste.com";
        SignupPage signup = autenticacao.preencherSignup("Arthur", email);

        assertNotNull(signup);
        assertDoesNotThrow(signup::preencherFormularioCompleto);
    }


    @Test
    @DisplayName("A criação de conta com email inválido deve falhar.")
    void deveValidarEmailInvalidoNoSignup() {
        HomePage home = new HomePage(driver);
        AutenticationPage autenticacao = home.clicarNoLinkSignup();

        autenticacao.preencherSignup("Arthur", "email-invalido");

        String mensagem = autenticacao.getMensagemValidacaoEmailSignup();

        assertNotNull(mensagem);
        assertFalse(mensagem.isEmpty());
    }

    @Test
    @DisplayName("Teste de sobrecarga - múltiplas tentativas de login")
    void testeSimplesDeSobrecargaLogin() {
        HomePage home = new HomePage(driver);
        AutenticationPage autenticacao = home.clicarNoLinkSignup();

        for (int i = 0; i < 10; i++) {
            autenticacao.preencherLogin("email@teste.com", "senhaErrada");
        }

        assertTrue(autenticacao.erroVisivel());
    }

    @Test
    void fuzzLoginComEmailsValidosAleatorios() {
        HomePage home = new HomePage(driver);
        AutenticationPage autenticacao = home.clicarNoLinkSignup();

        for (int i = 0; i < 15; i++) {
            String email = UUID.randomUUID().toString().replace("-", "") + "@teste.com";
            autenticacao.preencherLogin(email, "SenhaDoidaQualquer");

            assertTrue(autenticacao.erroVisivel());
        }
    }
}