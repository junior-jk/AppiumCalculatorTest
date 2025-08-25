import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.remote.options.BaseOptions;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.WebElement;

import java.net.URL;
import java.time.Duration;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CalculoElevacaoTest {

    private AndroidDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    public void setUp() throws Exception {
        BaseOptions options = new BaseOptions()
            .amend("platformName", "Android")
            .amend("appium:deviceName", "emulator-5554")
            .amend("appium:automationName", "UiAutomator2")
            .amend("appium:appPackage", "com.google.android.calculator")
            .amend("appium:appActivity", "com.android.calculator2.Calculator")
            .amend("appium:noReset", true);

        driver = new AndroidDriver(new URL("http://127.0.0.1:4723"), options);
        wait = new WebDriverWait(driver, Duration.ofMillis(5000));

        // Espera inicial para abrir a calculadora
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("1")));
    }

    @AfterAll
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/massa_elevacao.csv", numLinesToSkip = 1)
    void testPotencia(String base, String expoente, String esperado) {
        // Digitar base
        for (char c : base.toCharArray()) {
            wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId(String.valueOf(c)))).click();
        }

        // Pressionar botão "power" (ou "x^y")
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("power"))).click();

        // Digitar expoente
        for (char c : expoente.toCharArray()) {
            wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId(String.valueOf(c)))).click();
        }

        // Pressionar "="
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("equals"))).click();

        // Captura resultado
        WebElement resultEl = wait.until(ExpectedConditions.visibilityOf(
                driver.findElement(AppiumBy.id("com.google.android.calculator:id/result_final"))
        ));
        String result = resultEl.getText();

        // Valida resultado
        Assertions.assertEquals(esperado, result, "Falha no cálculo de " + base + " elevado a " + expoente);

        // Limpa para o próximo teste
        wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("clear"))).click();
    }
}
