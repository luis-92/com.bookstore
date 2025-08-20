package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;


@CucumberOptions(
	    features = "src/test/resources/features",
	    glue = {"com.luisramos.bookstore"},
	    plugin = {
	        "pretty",
	        "html:reports/cucumber-report.html",
	        "json:reports/cucumber.json"
	    },
	    monochrome = true
	)

public class CucumberTestRunner extends AbstractTestNGCucumberTests {
	  @Override
	  @DataProvider(parallel = true)
	  public Object[][] scenarios() {
	        return super.scenarios();
	    }
}
