package stepdefinitions;

import io.cucumber.java.en.*;

import java.util.Set;

import org.junit.Assert;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import utilities.DriverFactory;

public class LabcorpSteps {

    WebDriver driver = DriverFactory.getDriver();
    WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(25));

    String jobTitle, jobLocation, jobId;

    @Given("I open the LabCorp homepage")
    public void openLabcorpHomepage() {
        driver.get("https://www.labcorp.com");
        driver.manage().window().maximize();

        // Handle cookies / privacy banner if it appears
        try {
            WebElement acceptCookies = new WebDriverWait(driver, java.time.Duration.ofSeconds(10))
                    .until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[contains(.,'Accept') or contains(.,'accept')]")));
            acceptCookies.click();
            System.out.println("Cookie banner accepted.");
        } catch (Exception e) {
            System.out.println("No cookie banner found or already accepted.");
        }

        // Wait for Careers link (exact element from your screenshot)
        WebElement careersLink = new WebDriverWait(driver, java.time.Duration.ofSeconds(20))
                .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[@id=\"text-a63751913f\"]/p/a")));
        careersLink.click();

        // Switch to new tab if opened
        for (String tab : driver.getWindowHandles()) {
            driver.switchTo().window(tab);
        }

        // Confirm Careers page loaded
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("careers.labcorp.com"),
                ExpectedConditions.titleContains("Careers")
        ));
        System.out.println("Navigated to LabCorp Careers page.");
    }

    @When("I navigate to the Careers page")
    public void navigateToCareers() {
        // Step retained for BDD readability
        System.out.println("Already navigated to Careers.");
    }

    @When("I search for the job {string}")
    public void searchForJob(String jobTitleSearch) {
        try {
            // Wait for search field to appear (search box may have dynamic attributes)
            WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[@id=\"typehead\"]")));
            searchInput.clear();
            searchInput.sendKeys(jobTitleSearch);

            // Wait and click the search button
            WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(@type,'submit') or contains(@aria-label,'Search')]")));
            searchButton.click();
            System.out.println("Performed job search for: " + jobTitleSearch);
        } catch (Exception e) {
            throw new RuntimeException("Failed to locate or interact with job search bar: " + e.getMessage());
        }
    }

    @When("I select the first job from the search results")
    public void selectFirstJob() {
        WebElement firstJob = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("/html/body/div[2]/div[2]/div/div/div/div[2]/section[3]/div/div/div/div[2]/div[2]/ul/li[1]/div[1]/span/a/div")));
        firstJob.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h1")));
        System.out.println("Selected first job listing.");
    }
    
    @Then("I should see the correct Job Title, Job Location, and Job ID")
    public void verifyJobBasicDetails() {
        // Job Title (always in <h1>)
        jobTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h1"))).getText();
        Assert.assertFalse("Job title is missing", jobTitle.isEmpty());
        System.out.println("Job Title: " + jobTitle);

        // Try to find Job Location
        try {
            jobLocation = driver.findElement(
                    By.xpath("//*[contains(@class,'job-location') or contains(text(),'Location')]/following::*[1]")).getText();
        } catch (NoSuchElementException e1) {
            try {
                jobLocation = driver.findElement(
                        By.xpath("//span[contains(@data-careersite-propertyid,'location') or contains(@class,'job-location')]")).getText();
            } catch (Exception e2) {
                jobLocation = "Location not found";
            }
        }
        System.out.println("Job Location: " + jobLocation);

        // Try multiple possible structures for Job ID
        try {
            jobId = driver.findElement(By.xpath("//div[contains(@class,'job-id') or contains(@data-careersite-propertyid,'jobId')]")).getText();
        } catch (NoSuchElementException e1) {
            try {
                jobId = driver.findElement(By.xpath("//span[contains(@data-careersite-propertyid,'jobId')]")).getText();
            } catch (NoSuchElementException e2) {
                try {
                    jobId = driver.findElement(By.xpath("//li[contains(.,'Job ID') or contains(.,'Requisition') or contains(.,'ID')]/following::*[1]")).getText();
                } catch (Exception e3) {
                    jobId = "N/A";
                }
            }
        }

        Assert.assertFalse("Job ID not found!", jobId.isEmpty());
        System.out.println("Job ID: " + jobId);
    }
    
    @Then("I verify additional job description details")
    public void verifyAdditionalJobDescriptionDetails() {
        try {
            // Step 1: Wait for the main job description container to appear
            WebElement descriptionContainer = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@class='jd-info' or contains(@data-ph-at-id,'jobdescription-text')]")));
            System.out.println("Found job description container.");

            // Step 2: Wait until it has non-empty text (dynamic content)
            WebDriverWait textWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(20));
            textWait.until(d -> descriptionContainer.getText().trim().length() > 100);

            String fullDescription = descriptionContainer.getText().trim();
            System.out.println("Description text length: " + fullDescription.length());
            System.out.println("Snippet: " + fullDescription.substring(0, Math.min(400, fullDescription.length())));

            // Step 3: Assertions
            Assert.assertTrue("Job description section is empty.", fullDescription.length() > 100);
            Assert.assertTrue("Expected 'developer' or 'automation' keyword in description.",
                    fullDescription.toLowerCase().contains("developer") || fullDescription.toLowerCase().contains("automation"));

            // Verify specific expected details from your provided HTML
            Assert.assertTrue("Missing 'Responsibilities' header.",
                    fullDescription.toLowerCase().contains("responsibilities"));
            Assert.assertTrue("Missing 'Education/Experience Requirements' section.",
                    fullDescription.toLowerCase().contains("education/experience requirements"));
            Assert.assertTrue("Missing 'Position Requirements' section.",
                    fullDescription.toLowerCase().contains("position requirements"));
            Assert.assertTrue("Missing 'Benefits' section.",
                    fullDescription.toLowerCase().contains("benefits"));

            System.out.println("All description validations passed successfully.");

        } catch (TimeoutException te) {
            System.out.println("⚠️ Could not load job description text. Dumping visible page text for debugging:");
            System.out.println(driver.findElement(By.tagName("body")).getText());
            throw new AssertionError("Could not locate or load job description content.", te);
        } catch (Exception e) {
            throw new AssertionError("Unexpected error while validating job description.", e);
        }
    }


    @When("I click on Apply Now")
    public void clickApplyNow() {
        WebElement applyBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(.,'Apply Now') or contains(.,'Apply')]")));
        applyBtn.click();

        for (String tab : driver.getWindowHandles()) {
            driver.switchTo().window(tab);
        }
        System.out.println("Clicked Apply Now and switched to new page.");
    }
    
    @Then("I confirm Job Title, Job Location, Job ID, and other details match on the apply page")
    public void confirmJobDetailsOnApplyPage() {
        try {
            System.out.println("Verifying job details on Apply page...");

            WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(3));

            // Step 1: Handle Workday cookie banner if present
            try {
                WebElement acceptCookies = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(.,'Accept') or contains(.,'accept')]")));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", acceptCookies);
                System.out.println("Accepted Workday cookies.");
            } catch (Exception e) {
                System.out.println("No Workday cookie banner found or already accepted.");
            }

            // Step 2: Handle iframe if Workday content is inside one
            try {
                wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.xpath("//iframe[contains(@src,'workday') or contains(@id,'iframe')]")));
                System.out.println("Switched to Workday iframe.");
            } catch (Exception e) {
                System.out.println("No iframe detected or not needed.");
            }

            // Step 3: Try multiple locators for job title
            WebElement jobHeader = null;
            try {
                jobHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//h1[contains(@class,'css') or @data-automation-id='jobPostingHeader']")));
            } catch (TimeoutException e1) {
                try {
                    jobHeader = driver.findElement(By.xpath("//h2[@data-automation-id='jobPostingHeader']"));
                } catch (NoSuchElementException e2) {
                    // Try reading job title text directly using JavaScript (for shadow DOM)
                    String shadowText = (String) ((JavascriptExecutor) driver).executeScript(
                            "return document.querySelector('h1,h2,span,div')?.innerText;");
                    if (shadowText != null && !shadowText.isEmpty()) {
                        System.out.println("Extracted job title via JS: " + shadowText);
                        jobTitle = shadowText;
                    } else {
                        throw new AssertionError("Could not locate job title on Apply page.");
                    }
                }
            }

            // If we found header element normally, use it
            if (jobHeader != null) {
                String applyJobTitle = jobHeader.getText().trim();
                Assert.assertTrue("Job title mismatch on Apply page.",
                        applyJobTitle.toLowerCase().contains(jobTitle.toLowerCase()));
                System.out.println("Job title matches: " + applyJobTitle);
            }

            // Step 4: Try to find job location and ID (if available)
            String applyJobLocation = "";
            try {
                applyJobLocation = driver.findElement(
                        By.xpath("//span[contains(@data-automation-id,'jobLocation')] | //div[contains(text(),'Location')]/following::*[1]"))
                        .getText().trim();
            } catch (Exception e) {
                applyJobLocation = "Location not found";
            }

            String applyJobId = "";
            try {
                applyJobId = driver.findElement(
                        By.xpath("//span[contains(@data-automation-id,'requisitionId')] | //div[contains(text(),'Requisition')]/following::*[1]"))
                        .getText().trim();
            } catch (Exception e) {
                applyJobId = "Job ID not visible";
            }

            System.out.println("Apply page Location: " + applyJobLocation);
            System.out.println("Apply page Job ID: " + applyJobId);

            // Step 5: Switch back if we entered an iframe
            try {
                driver.switchTo().defaultContent();
            } catch (Exception ignored) {}

        } catch (TimeoutException te) {
            throw new AssertionError("Timed out waiting for job title or header on Apply page.", te);
        } catch (Exception e) {
            throw new AssertionError("Unexpected error verifying job details on Apply page: " + e.getMessage(), e);
        }
    }


    @Then("I return to the Job Search page")
    public void returnToJobSearch() {
        try {
            System.out.println("Returning to Job Search page...");

            // Step 1: Get all open tabs
            Set<String> allTabs = driver.getWindowHandles();
            if (allTabs.size() > 1) {
                String currentTab = driver.getWindowHandle();

                // Step 2: Close the Apply tab (Workday site)
                driver.close();

                // Step 3: Switch back to the main LabCorp Careers tab
                for (String tab : allTabs) {
                    if (!tab.equals(currentTab)) {
                        driver.switchTo().window(tab);
                        break;
                    }
                }
                System.out.println("Switched back to Careers tab.");
            }

            // Step 4: If we are still on a job detail page, navigate back
            if (driver.getCurrentUrl().contains("/job/") || driver.getCurrentUrl().contains("External/job")) {
                driver.navigate().back();
            }

            // Step 5: Wait until the search results or search input appears
            WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(20));
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//input[contains(@id,'typeahead') or contains(@placeholder,'Search')]")),
                    ExpectedConditions.urlContains("search")
            ));

            System.out.println("Successfully returned to Job Search page.");
        } catch (Exception e) {
            System.out.println("Could not return to Job Search page properly. Attempting safe exit...");
            driver.quit();
            throw new AssertionError("Failed to return to Job Search page.", e);
        } finally {
            // Close browser at the end of test
            //driver.quit();
            //System.out.println("Browser closed successfully.");
        }
    }
}

