package orangehrmAutomation;
 
import java.time.Duration;
import java.util.List;
 
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
 
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
 
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
 
import io.github.bonigarcia.wdm.WebDriverManager;
 
public class OrangeHRM_DeleteSkillSet {
     //test data
    private static final String BASE_URL =
            "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";
    private static final String USERNAME = "Admin";
    private static final String PASSWORD = "admin123";
 
    private static WebDriver driver;
    private static WebDriverWait wait;
 
    public static void main(String[] args) {
    	//default - chrome browser
        String browser = System.getProperty("browser", "chrome").toLowerCase();
 
        //creating broser specific web driver
        driver = createDriver(browser);
        //explicit wait
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
 
        try {
            driver.get(BASE_URL);
            driver.manage().window().maximize();
 
            //methods that are called
            login(USERNAME, PASSWORD);
            
            //admin-job-job categories
            addJobCategory("Test Engineer");
            deleteRowFromTableByName("Test Engineer");
 
            //admin- organisation-loaction
            String locationName = "Test Location " + System.currentTimeMillis();
            addLocation(locationName, "India", "Chennai", "Tamil Nadu", "600001");
            deleteLocationByName(locationName);
 
            //admin-qualification-skills
            addSkill("Testing Demo", "Skill created for automation demo");
            deleteSkillByName("Testing Demo");
 
            //verify skill is deleted
            boolean deleted = verifySkillDeleted("Testing Demo");
            System.out.println("Skill 'Testing Demo' deleted? => " + deleted);
 
            logout();
 
            //brower closes, even if exception happen
        } finally {
            if (driver != null) driver.quit();
        }
    }
   //using switch case for multi browser execution
    private static WebDriver createDriver(String browser) {
        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                return new FirefoxDriver();
            case "edge":
                WebDriverManager.edgedriver().setup();
                return new EdgeDriver();
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver();
        }
    }
    //executes login
    private static void login(String user, String pass) {
        WebElement username = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
        WebElement password = driver.findElement(By.name("password"));
        WebElement loginBtn = driver.findElement(By.cssSelector("button[type='submit']"));
 
        username.sendKeys(user);
        password.sendKeys(pass);
        loginBtn.click();
        
        //verifying left side panel is appear
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("aside.oxd-sidepanel")));
    }
    //code for general task like click sidemenu, top menu, topmenu item,add button, save button
    //clicking items on left menu
    private static void clickSideMenu(String menuText) {
        By menu = By.xpath("//span[normalize-space()='" + menuText + "']/ancestor::a");
        wait.until(ExpectedConditions.elementToBeClickable(menu)).click();
    }
//click top bar menu
    private static void openTopMenu(String topMenuText) {
        By menu = By.xpath("//nav[contains(@class,'oxd-topbar-body-nav')]//span[normalize-space()='" + topMenuText + "']");
        wait.until(ExpectedConditions.elementToBeClickable(menu)).click();
    }
//click item inside top menu
    private static void clickTopMenuItem(String itemText) {
        By item = By.xpath("//ul[contains(@class,'oxd-dropdown-menu')]//a[normalize-space()='" + itemText + "']");
        wait.until(ExpectedConditions.elementToBeClickable(item)).click();
    }
    //click add button
    private static void clickAddButton() {
        By addBtn = By.xpath("//button[normalize-space()='Add']");
        wait.until(ExpectedConditions.elementToBeClickable(addBtn)).click();
    }
//click save button
    private static void clickSaveButton() {
        By saveBtn = By.xpath("//button[normalize-space()='Save']");
        wait.until(ExpectedConditions.elementToBeClickable(saveBtn)).click();
    }
     //adding job category - Test Engineer
    private static void addJobCategory(String categoryName) {
        clickSideMenu("Admin");
        openTopMenu("Job");
        clickTopMenuItem("Job Categories");
        clickAddButton();
        By nameInput = By.xpath("//label[normalize-space()='Name']/../following-sibling::div/input");
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput)).sendKeys(categoryName);
        clickSaveButton();
        wait.until(ExpectedConditions.visibilityOfElementLocated(rowByName(categoryName)));
    }
     //deleting the job category by row name
    private static void deleteRowFromTableByName(String name) {
        By row = rowByName(name);
        By deleteBtnInRow = By.xpath("//div[@role='row' and .//div[normalize-space()='" + name + "']]//button[.//i[contains(@class,'bi-trash')]]");
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtnInRow)).click();
        By yesDelete = By.xpath("//button[normalize-space()='Yes, Delete']");
        wait.until(ExpectedConditions.elementToBeClickable(yesDelete)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(row));
    }
    //add location
    private static void addLocation(String locationName, String country, String city, String state, String zip) {
        clickSideMenu("Admin");
        openTopMenu("Organization");
        clickTopMenuItem("Locations");
        clickAddButton();
        By nameInput = By.xpath("//label[normalize-space()='Name']/../following-sibling::div/input");
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput)).sendKeys(locationName);
        By countryDropdown = By.xpath("//label[normalize-space()='Country']/../following-sibling::div//div[contains(@class,'oxd-select-text')]");
        wait.until(ExpectedConditions.elementToBeClickable(countryDropdown)).click();
        By option = By.xpath("//div[@role='listbox']//span[normalize-space()='" + country + "']");
        wait.until(ExpectedConditions.elementToBeClickable(option)).click();
        typeIfPresent("City", city);
        typeIfPresent("State/Province", state);
        typeIfPresent("Zip/Postal Code", zip);
        clickSaveButton();
        wait.until(ExpectedConditions.visibilityOfElementLocated(rowByName(locationName)));
    }
//delete the created location
    private static void deleteLocationByName(String locationName) {
        deleteRowFromTableByName(locationName);
    }
 
    private static void typeIfPresent(String label, String value) {
        if (value == null) return;
        
        By input = By.xpath("//label[normalize-space()='" + label + "']/../following-sibling::div/input");
        List<WebElement> elements = driver.findElements(input);
        if (!elements.isEmpty()) {
            elements.get(0).clear();
            elements.get(0).sendKeys(value);
        }
    }
    //adding skill - testing demo
    private static void addSkill(String skillName, String description) {
        clickSideMenu("Admin");
        openTopMenu("Qualifications");
        clickTopMenuItem("Skills");
        clickAddButton();
        By nameInput = By.xpath("//label[normalize-space()='Name']/../following-sibling::div/input");
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput)).sendKeys(skillName);
        By descTextArea = By.xpath("//label[normalize-space()='Description']/../following-sibling::div/textarea");
        List<WebElement> desc = driver.findElements(descTextArea);
        if (!desc.isEmpty()) desc.get(0).sendKeys(description);
        clickSaveButton();
        wait.until(ExpectedConditions.visibilityOfElementLocated(rowByName(skillName)));
    }
    //deleting the created skill
    private static void deleteSkillByName(String skillName) {
        deleteRowFromTableByName(skillName);
    }
    //verifying wheather skill is deleted
    private static boolean verifySkillDeleted(String skillName) {
        clickSideMenu("Admin");
        openTopMenu("Qualifications");
        clickTopMenuItem("Skills");
        By searchNameInput = By.xpath("//label[normalize-space()='Name']/../following-sibling::div/input");
        List<WebElement> searchBoxes = driver.findElements(searchNameInput);
        if (!searchBoxes.isEmpty()) {
            searchBoxes.get(0).clear();
            searchBoxes.get(0).sendKeys(skillName);
            By searchBtn = By.xpath("//button[normalize-space()='Search']");
            List<WebElement> searchBtnEl = driver.findElements(searchBtn);
            if (!searchBtnEl.isEmpty()) searchBtnEl.get(0).click();
        }
        return !isPresent(rowByName(skillName), 3);  //retrn true if not present
    }
    //logout method
    private static void logout() {
        By userDropdown = By.cssSelector("span.oxd-userdropdown-tab");
        wait.until(ExpectedConditions.elementToBeClickable(userDropdown)).click();
        By logout = By.xpath("//a[normalize-space()='Logout']");
        wait.until(ExpectedConditions.elementToBeClickable(logout)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
    }
    //method in verifying skill deleted
    private static By rowByName(String name) {
        return By.xpath("//div[@role='row' and .//div[normalize-space()='" + name + "']]");
    }
    //checking wheather the deleted skill is present
    private static boolean isPresent(By locator, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
 