# Software Testing Projects

These are some of my lab assignments from the Software Testing course at Vilnius University (spring 2026).

## UI testing
I used Java, Selenium WebDriver and TestNG to test an e-commerce workflow on Demo Web Shop and different UI elements on DemoQA. The tests cover the shopping cart, pagination, a progress bar and dynamic properties. I also made a data-driven version of the e-commerce test using a JSON file.

To run the suite, install Java 22, Maven and Chrome. Set DEMO_SHOP_EMAIL and DEMO_SHOP_PASSWORD to your own demo account credentials. Copy ui-testing/src/test/resources/testdata.example.json to testdata.json in the same folder and fill in the demo account details. From ui-testing, run:

    mvn test -Dsurefire.suiteXmlFiles=suite.xml

The saved lab run reported 5 tests, 0 failures.

## API testing
I used Postman and Newman to test the Gmail API. The collection sends an email, creates a label, adds the label to the email, checks the results and cleans up the test data.

Use your own test email account and OAuth access token with the required Gmail permissions. Set GMAIL_ACCESS_TOKEN and GMAIL_TEST_EMAIL locally, then run api-testing/run_tests.bat on Windows with Newman installed. The collection can also be imported into Postman using the access_token and user_email environment variables.

The saved Newman run reported 6 requests and 10 assertions, with no failed assertions.

## Performance testing
I used Apache JMeter to test the RESTful Booker API and the Demoblaze website. The API scenario covers authentication and creating, reading, updating and deleting a booking. The website scenario covers an e-commerce workflow. The aggregate results from my lab runs are included.

For the API test, supply the demo service credentials as the JMeter properties BOOKER_USERNAME and BOOKER_PASSWORD. The website test creates a demo user and uses a test password, which can be overridden with the DEMO_BLAZE_PASSWORD property. Open the JMX files in JMeter to review the scenarios. Only run load tests against an environment you have permission to test.

These are academic examples, not production-ready tests. The saved results are from the original coursework runs; the sanitised copies have not been rerun. Account details and raw output were removed before sharing.
