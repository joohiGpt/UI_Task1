Feature:LabCorp Careers Job Search and Validation

  Scenario: Verify Job Details and Apply Flow on LabCorp Careers
    Given I open the LabCorp homepage
    When I navigate to the Careers page
    And I search for the job "QA Test Automation Developer"
    And I select the first job from the search results
    Then I should see the correct Job Title, Job Location, and Job ID
    And I verify additional job description details
    When I click on Apply Now
    Then I confirm Job Title, Job Location, Job ID, and other details match on the apply page
    And I return to the Job Search page
