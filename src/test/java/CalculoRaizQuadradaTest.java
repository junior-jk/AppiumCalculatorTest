import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.remote.options.BaseOptions;
import io.appium.java_client.AppiumBy;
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
public class CalculoRaizQuadradaTest {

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
                .amend("appium:noReset", true)
                .amend("appium:fullReset", false);

        driver = new AndroidDriver(new URL("http://127.0.0.1:4723"), options);
        wait = new WebDriverWait(driver, Duration.ofMillis(5000));

        // Espera inicial para abrir a calculadora
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("1")));
    }

    @AfterAll
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/massa_raizquadrada.csv", numLinesToSkip = 1)
    void testRaizQuadrada(String operacao, String entrada, String esperado) {

        clicarBotaoRaizQuadrada();

        // Digita cada número da entrada
        for (char c : entrada.toCharArray()) {
            String digitId = "com.google.android.calculator:id/digit_" + c;
            driver.findElement(AppiumBy.id(digitId)).click();
        }

        // Aperta "="
        driver.findElement(AppiumBy.id("com.google.android.calculator:id/eq")).click();

        // Lê o resultado
        WebElement result = wait.until(ExpectedConditions.presenceOfElementLocated(
                AppiumBy.id("com.google.android.calculator:id/result_final")));

        // Valida
        assertEquals(esperado, result.getText(),
                () -> "Falhou para operação " + operacao + " com entrada " + entrada);

        // Limpa a calculadora
        driver.findElement(AppiumBy.accessibilityId("clear")).click();
    }

    private void clicarBotaoRaizQuadrada() {
        try {
            // Expande funções avançadas, se necessário
            WebElement expandir = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.id("com.google.android.calculator:id/collapse_expand")));
            expandir.click();

            // Espera e clica no botão √
            WebElement raiz = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.id("com.google.android.calculator:id/op_sqrt")));
            raiz.click();
        } catch (Exception e) {
            System.out.println("Erro ao clicar no botão √: " + e.getMessage());
        }
    }
}
