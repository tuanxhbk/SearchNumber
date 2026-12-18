package TestFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import POM.Vietstock.StockChartPage;
import Util.Constant;
import Util.ExcelUtils;
import Util.FileUtils;
import Util.ImageUtils;
import io.github.bonigarcia.wdm.WebDriverManager;

public class TestScreenshotChartLogin {

    WebDriver driver;

    @Before
    public void SetUp() {
        WebDriverManager.firefoxdriver().setup();

        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("-headless");
        driver = new FirefoxDriver(options);
        driver.manage().window().maximize();
    }

    @Test
    public void TestScreenshotDailyChartHSXWithSavedChart() throws Exception {
        captureDailyCharts(
                Constant.HSX_STOCK_LIST,
                Constant.HSX_STOCK_LIST_SHEET_NAME,
                Constant.HSX_STOCK_COLUMN_INDEX,
                Constant.HSX_STOCK_SYMBOL_START_INDEX,
                Constant.HSX_STOCK_SYMBOL_END_INDEX,
                Constant.HSX_CHART_SCREENSHOT_FOLDER);
    }

    @Test
    public void TestScreenshotDailyChartHNXWithSavedChart() throws Exception {
        captureDailyCharts(
                Constant.HNX_STOCK_LIST,
                Constant.HNX_STOCK_LIST_SHEET_NAME,
                Constant.HNX_STOCK_COLUMN_INDEX,
                Constant.HNX_STOCK_SYMBOL_START_INDEX,
                Constant.HNX_STOCK_SYMBOL_END_INDEX,
                Constant.HNX_CHART_SCREENSHOT_FOLDER);
    }

    @Test
    public void TestScreenshotDailyChartUPCOMWithSavedChart() throws Exception {
        captureDailyCharts(
                Constant.UPCOM_STOCK_LIST,
                Constant.UPCOM_STOCK_LIST_SHEET_NAME,
                Constant.UPCOM_STOCK_COLUMN_INDEX,
                Constant.UPCOM_STOCK_SYMBOL_START_INDEX,
                Constant.UPCOM_STOCK_SYMBOL_END_INDEX,
                Constant.UPCOM_CHART_SCREENSHOT_FOLDER);
    }

    private void captureDailyCharts(String stockListPath, String sheetName,
                                    int stockColumnIndex, int startRow, int endRow,
                                    String screenshotFolder) throws Exception {
        try (FileInputStream input = new FileInputStream(new File(stockListPath));
             XSSFWorkbook workbook = new XSSFWorkbook(input)) {
            XSSFSheet sheet = workbook.getSheet(sheetName);
            List<String> symbols = ExcelUtils.getDataInColumnFromTo(
                    sheet, stockColumnIndex, startRow, endRow);

            takeChartScreenshots(symbols, screenshotFolder);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void takeChartScreenshots(List<String> symbols, String screenshotFolder)
            throws Exception {
        driver.get(Constant.BASE_STOCK_CHART_URL_2);
        StockChartPage stockChartPage = new StockChartPage(driver);
        stockChartPage.Login(Constant.VIETSTOCK_USERNAME, Constant.VIETSTOCK_PASSWORD);
        Thread.sleep(2000);
        stockChartPage.LoadChart();
        Thread.sleep(2000);

        for (String symbol : symbols) {
            System.out.println("Process symbol: " + symbol);
            stockChartPage.SearchSymbol(symbol);

            String screenshotPath = FileUtils.getImageFilePath(
                    screenshotFolder, symbol, "png");
            ImageUtils.takeScreenShot(driver, screenshotPath);
            Thread.sleep(2000);
        }
    }

    @After
    public void TearDown() {
        driver.quit();
    }
}
