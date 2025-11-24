import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.withText;
import static com.codeborne.selenide.Selenide.*;

public class DeliveryTest {

    @BeforeAll
    static void setUpAll() {
        // Самое важное для задания: Подключаем "слушателя" Allure
        // Он будет делать скриншоты и сохранять логи шагов автоматически
        SelenideLogger.addListener("allure", new AllureSelenide());
    }

    @AfterAll
    static void tearDownAll() {
        // Удаляем слушателя после тестов, чтобы не забивать память
        SelenideLogger.removeListener("allure");
    }

    @BeforeEach
    void setup() {
        // Открываем приложение перед каждым тестом
        Configuration.headless = true; // Запуск без отображения браузера (можно убрать для отладки)
        open("http://localhost:9999");
    }

    @Test
    void shouldScheduleMeeting() {
        // Генерация даты (сегодня + 3 дня)
        String date = LocalDate.now().plusDays(3).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        // 1. Ввод города
        $("[data-test-id=city] input").setValue("Казань");

        // 2. Ввод даты (очистка поля и ввод новой)
        $("[data-test-id=date] input").doubleClick().sendKeys(Keys.BACK_SPACE);
        $("[data-test-id=date] input").setValue(date);

        // 3. Ввод имени
        $("[data-test-id=name] input").setValue("Петров Иван");

        // 4. Ввод телефона
        $("[data-test-id=phone] input").setValue("+79000000000");

        // 5. Чекбокс согласия
        $("[data-test-id=agreement]").click();

        // 6. Кнопка "Запланировать"
        $$("button").find(exactText("Запланировать")).click();

        // 7. Проверка всплывающего окна (ждем до 15 секунд)
        $(withText("Успешно!")).shouldBe(visible, Duration.ofSeconds(15));
        $(".notification__content")
                .shouldHave(text("Встреча успешно запланирована на " + date))
                .shouldBe(visible);
    }
}