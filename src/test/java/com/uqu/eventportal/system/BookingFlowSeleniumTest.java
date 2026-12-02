package com.uqu.eventportal.system;

import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.entity.Workshop;
import com.uqu.eventportal.entity.WorkshopStatus;
import com.uqu.eventportal.repository.UserRepository;
import com.uqu.eventportal.repository.WorkshopRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Owner: Mashael — automated SYSTEM test in a real Chrome browser.
 * Flow: student logs in -> sees the workshop in the catalog -> reserves a seat -> ticket shows "Confirmed" + QR.
 * Needs Google Chrome installed. Selenium Manager downloads the driver automatically.
 * Run without a window: add VM option -Dheadless=true
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:seleniumdb;MODE=MySQL;DB_CLOSE_DELAY=-1")
class BookingFlowSeleniumTest {

    private static final String WORKSHOP_TITLE = "Selenium Test Workshop";

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkshopRepository workshopRepository;

    private WebDriver driver;
    private Long workshopId;

    @BeforeEach
    void setUp() {
        // a published workshop next week, created by the demo coordinator
        User coordinator = userRepository.findByEmail("coordinator@uqu.edu.sa").orElseThrow();
        Workshop w = new Workshop();
        w.setCoordinator(coordinator);
        w.setTitle(WORKSHOP_TITLE);
        w.setDescription("Created by the Selenium system test");
        w.setDepartment("Computer Science");
        w.setLocation("Building 12, Hall A");
        w.setStartTime(LocalDateTime.now().plusDays(7));
        w.setEndTime(LocalDateTime.now().plusDays(7).plusHours(2));
        w.setMaxCapacity(30);
        w.setStatus(WorkshopStatus.PUBLISHED);
        workshopId = workshopRepository.save(w).getId();

        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void student_logsIn_booksWorkshop_andSeesQrTicket() {
        String base = "http://localhost:" + port;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // 1) Login as the demo student
        driver.get(base + "/login.html");
        driver.findElement(By.id("email")).sendKeys("student@uqu.edu.sa");
        driver.findElement(By.id("password")).sendKeys("Password123");
        driver.findElement(By.id("submitBtn")).click();

        // 2) Student lands on the catalog and sees the published workshop
        wait.until(ExpectedConditions.urlContains("/catalog.html"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("workshops"), WORKSHOP_TITLE));

        // 3) Open the workshop and reserve a seat
        driver.get(base + "/workshop.html?id=" + workshopId);
        wait.until(ExpectedConditions.elementToBeClickable(By.id("reserveBtn"))).click();

        // 4) The ticket page opens with status "Confirmed" and a QR image
        wait.until(ExpectedConditions.urlContains("/ticket.html"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("status"), "Confirmed"));

        assertEquals("Confirmed", driver.findElement(By.id("status")).getText());

        // 5) Wait until the QR image has really loaded from /api/bookings/{id}/qr (naturalWidth > 0)
        WebElement qr = driver.findElement(By.id("qrCode"));
        wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return arguments[0].complete && arguments[0].naturalWidth > 0;", qr)));

        assertTrue(qr.getAttribute("src").contains("/qr"), "QR image should come from the QR endpoint");
        assertTrue(qr.isDisplayed(), "QR code should be visible");
    }
}
