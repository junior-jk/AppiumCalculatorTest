import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.remote.options.BaseOptions;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URL;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CalculoInversaoTest {

    private AndroidDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    void setUp() throws Exception {
        var options = new BaseOptions()
                .amend("platformName", "Android")
                .amend("appium:deviceName", "emulator-5554")
                .amend("appium:automationName", "UiAutomator2")
                .amend("appium:appPackage", "com.google.android.calculator")
                .amend("appium:appActivity", "com.android.calculator2.Calculator")
                .amend("appium:noReset", true);

        driver = new AndroidDriver(new URL("http://127.0.0.1:4723"), options);
        wait = new WebDriverWait(driver, Duration.ofMillis(8000));

        // Espera inicial para garantir que a calculadora está pronta
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("1")));

        // Clica no botão INV apenas uma vez
        clicarBotaoInv();
    }

    @AfterAll
    public void tearDownAll() {
        if (driver != null) {
            driver.quit();
        }
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/massa_inversao.csv", numLinesToSkip = 1)
    void testInversao(String funcao, String entradaStr, int esperadoEmGraus) {
        selecionarFuncao(funcao);   // Seleciona arcsin, arccos ou arctan
        digitarValor(entradaStr);
        garantirModoGraus();
        driver.findElement(AppiumBy.id("com.google.android.calculator:id/eq")).click();
        validarResultado(entradaStr, esperadoEmGraus);
        driver.findElement(AppiumBy.accessibilityId("clear")).click();
    }

    private void clicarBotaoInv() {
        try {
            WebElement expandir = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.id("com.google.android.calculator:id/collapse_expand")));
            expandir.click();

            WebElement invButton = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.id("com.google.android.calculator:id/toggle_inv")));
            invButton.click();
        } catch (Exception e) {
            System.out.println("Botão INV não encontrado ou não clicável: " + e.getMessage());
        }
    }

    private void selecionarFuncao(String funcao) {
        switch (funcao.toLowerCase()) {
            case "arcsin":
                driver.findElement(AppiumBy.id("com.google.android.calculator:id/fun_arcsin")).click();
                break;
            case "arccos":
                driver.findElement(AppiumBy.id("com.google.android.calculator:id/fun_arccos")).click();
                break;
            case "arctan":
                driver.findElement(AppiumBy.id("com.google.android.calculator:id/fun_arctan")).click();
                break;
            default:
                throw new IllegalArgumentException("Função desconhecida: " + funcao);
        }
    }

    private void digitarValor(String valor) {
        for (char c : valor.toCharArray()) {
            String id;
            if (c == '-') {
                id = "op_sub";
            } else if (c == '.') {
                id = "dec_point";
            } else {
                id = "digit_" + c;
            }
            driver.findElement(AppiumBy.id("com.google.android.calculator:id/" + id)).click();
        }
    }

    private void garantirModoGraus() {
        WebElement modeButton = driver.findElement(AppiumBy.id("com.google.android.calculator:id/mode"));
        if (modeButton.getText().equalsIgnoreCase("RAD")) {
            modeButton.click(); // troca para DEG
        }
    }

    private void validarResultado(String entradaStr, int esperadoEmGraus) {
        WebElement result = wait.until(ExpectedConditions.presenceOfElementLocated(
                AppiumBy.id("com.google.android.calculator:id/result_final")));
        String valorCalculadora = result.getText()
                .replace("°", "")
                .replace("−", "-")
                .trim();

        double valorNumerico = Double.parseDouble(valorCalculadora);
        int resultadoCalculadora = (int) Math.round(valorNumerico);

        assertEquals(esperadoEmGraus, resultadoCalculadora,
                "Falhou para entrada " + entradaStr + " (esperado: " + esperadoEmGraus + ")");
    }
}
