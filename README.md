# 🧪 LabCorp Careers Automation Test (Selenium + Cucumber BDD)

This project automates navigation through the **LabCorp Careers portal** and validates details of a specific job posting.

It is implemented using:
- **Java**
- **Selenium WebDriver**
- **Cucumber (BDD)**

> ✅ You can also re-implement the same in **C# with SpecFlow/ReqnRoll**, as both follow a similar BDD pattern.

---

## 🧭 Project Overview

The automated test performs end-to-end validation of a LabCorp job listing, confirming key job details (title, location, ID, and descriptive text).

### 🎯 Objective:
To demonstrate automation skills using Selenium and Cucumber in a **Behavior-Driven Development (BDD)** structure.

---

## 🧩 Test Flow

### 🧠 Functional Steps

1️⃣ **Launch Browser**  
   - Open Chrome and navigate to [www.labcorp.com](https://www.labcorp.com)

2️⃣ **Navigate to Careers Page**  
   - Click on the **“Careers”** link from the homepage.

3️⃣ **Search for a Job**  
   - Use the careers search bar to find a specific active position.  
     Example: `"QA Test Automation Developer"`

4️⃣ **Open Job Listing**  
   - Click on the matching job title to open its detailed page.

5️⃣ **Validate Job Information**  
   Perform assertions on:
   - ✅ Job Title  
   - ✅ Job Location  
   - ✅ Job ID  
   - ✅ Additional text verifications:
     - First sentence of the **third paragraph** under Description/Introduction
     - Second bullet point under **Management Support**
     - Third **Requirement**
     - First **Suggested Tool** under automation tools list

6️⃣ **Click Apply Now**  
   - On the application page, validate that:
     - Job Title  
     - Job Location  
     - Job ID  
     - Another chosen text  
     all match the information from the previous page.

7️⃣ **Return to Job Search**  
   - Verify that the return navigation brings the user back to the search results page.

---

## 🧠 Example Assertions

> (These will change based on the job listing selected)

| Field | Expected Example |
|--------|------------------|
| Job Title | `QA Test Automation Developer` |
| Job Location | `Durham, North Carolina, United States` |
| Job ID | `2345678` |
| Description | “The right candidate for this role will participate in the test automation technology development and best practice models.” |
| Management Support | “Prepare test plans, budgets, and schedules.” |
| Requirements | “5+ years of experience in QA automation development and scripting.” |
| Tools | Contains “Selenium” |

---

## 🧱 Tech Stack

| Component | Tool / Framework |
|------------|------------------|
| Language | Java 11+ |
| Test Framework | Cucumber (BDD) |
| Browser Automation | Selenium WebDriver |
| Reporting | Cucumber HTML Reports |
| Browser | Google Chrome |
| Build Tool | Maven |

---

## 📁 Project Structure

src
├── main
│ └── java
│ └── utils
│ └── DriverFactory.java
└── test
├── java
│ ├── stepdefinitions
│ │ ├── LabCorpSteps.java
│ │ └── Hooks.java
│ └── runners
│ └── TestRunner.java
└── resources
└── features
└── labcorp_job_validation.feature


---

## 🧩 BDD Feature Example

**`labcorp_job_validation.feature`**
```gherkin
Feature: Validate LabCorp Job Details

  Scenario: Verify job details and apply page information consistency
    Given I open the Chrome browser
    When I navigate to "https://www.labcorp.com"
    And I click on the "Careers" link
    And I search for job title "QA Test Automation Developer"
    And I open the job listing titled "QA Test Automation Developer"
    Then I should see the Job Title as "QA Test Automation Developer"
    And I should see the Job Location as "Durham, North Carolina, United States"
    And I should see the Job ID displayed
    And I verify description contains "The right candidate for this role will participate in the test automation technology development and best practice models."
    And I verify management support includes "Prepare test plans, budgets, and schedules."
    And I verify requirements include "5+ years of experience in QA automation development and scripting."
    And I verify suggested automation tools contain "Selenium"
    When I click "Apply Now"
    Then I should see the same Job Title, Location, and ID on the application page
    And I click "Return to Job Search"
⚙️ Wait Strategies Implemented
Explicit Wait for page load and job listings visibility
Fluent Wait for dynamic job content sections
Implicit Wait for element search consistency

Locator strategies used:
By.id()
By.xpath()
By.cssSelector()
By.linkText()

🧠 Best Practices Followed
Page Object Model (POM) structure
Explicit waits for stable synchronization
Multiple locator strategies (By.id, By.cssSelector, By.xpath)
Assertions using JUnit
Cross-verification between job detail and application pages
Cucumber hooks for setup and teardown

🧑‍💻 Author
Joohi Gupta
💻 GitHub: @joohiGpt
📧 your_email@example.com
