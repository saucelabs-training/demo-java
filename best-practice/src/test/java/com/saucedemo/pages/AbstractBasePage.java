package com.saucedemo.pages;


import static com.saucedemo.Constants.WEB_URL;

import java.util.Map;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/** All page objects inherit from the base page. */
public abstract class AbstractBasePage {
  protected final WebDriver driver;

  public AbstractBasePage(WebDriver driver) {
    this.driver = driver;
  }

  public WebDriver getDriver() {
    return this.driver;
  }

  /** Executes a visual test. */
  public final void takeSnapshot() {
    ((JavascriptExecutor) driver)
        .executeScript("/*@visual.snapshot*/", this.getClass().getSimpleName());
  }

  public void visit() {
    driver.get(WEB_URL + getPagePart());
  }

  public abstract String getPagePart();

  /**
   * Screener uses this JavaScript to provide results of visual snapshot.
   *
   * @return Map of visual results
   */
  @SuppressWarnings("unchecked")
  public Map<String, Object> getVisualResults() {
    return (Map<String, Object>) ((JavascriptExecutor) driver).executeScript("/*@visual.end*/");
  }
}
