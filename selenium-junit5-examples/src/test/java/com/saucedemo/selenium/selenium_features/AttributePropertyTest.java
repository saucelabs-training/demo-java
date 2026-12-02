package com.saucedemo.selenium.selenium_features;

import com.saucedemo.selenium.TestBase;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

public class AttributePropertyTest extends TestBase {
  private static final String BASE_URL = "https://the-internet.herokuapp.com";

  @BeforeEach
  public void setup(TestInfo testInfo) {
    startChromeSession(testInfo);
  }

  /**
   * Property and Attribute often return the same value (especially in Java, since values are
   * converted to Strings, but they are different attribute is defined in html spec:
   * https://dom.spec.whatwg.org/#concept-element-attribute property is defined in ecma spec:
   * https://262.ecma-international.org/5.1/#sec-4.3.26
   *
   * <p>WebElement#getAttribute guesses which value you want from an element's attribute or property
   * value and returns that
   *
   * <p>Since this doesn't make sense in a specification, w3c defines 2 new endpoints, made
   * available in Selenium as: WebElement#getDomProperty and WebElement#getDomAttribute
   *
   * <p>The old behavior with the existing method is still available, but executes a large
   * javascript blob New behavior should be preferred for performance and preciseness
   */
  @DisplayName("getDomProperty returns false, getDomAttribute returns null")
  @Test
  public void domPropertyReturnsFalseInsteadOfNullForBoolean() {
    driver.navigate().to(BASE_URL + "/checkboxes");
    WebElement element = driver.findElement(By.cssSelector("#checkboxes input:nth-of-type(2)"));

    Assertions.assertEquals("true", element.getAttribute("checked"));
    Assertions.assertEquals("true", element.getDomProperty("checked"));

    element.click();

    Assertions.assertNull(element.getAttribute("checked"));
    Assertions.assertEquals("false", element.getDomProperty("checked"));
  }

  @DisplayName("getDomProperty Boolean result updates, getDomAttribute does not")
  @Test
  public void attributePropertyDoesNotUpdateBoolean() {
    driver.navigate().to(BASE_URL + "/checkboxes");
    WebElement element = driver.findElement(By.cssSelector("#checkboxes input:nth-of-type(2)"));

    Assertions.assertEquals("true", element.getAttribute("checked"));
    Assertions.assertEquals("true", element.getDomAttribute("checked"));
    Assertions.assertEquals("true", element.getDomProperty("checked"));

    // This page's click handler also updates the attribute, so change only the property.
    ((JavascriptExecutor) driver).executeScript("arguments[0].checked = false;", element);

    Assertions.assertNull(element.getAttribute("checked"));
    Assertions.assertEquals("false", element.getDomProperty("checked"));
    Assertions.assertEquals("true", element.getDomAttribute("checked"));
  }

  @DisplayName("getDomProperty String result updates, getDomAttribute does not")
  @Test
  public void attributePropertyDoesNotUpdateString() {
    driver.navigate().to(BASE_URL + "/login");
    WebElement element = driver.findElement(By.id("username"));

    Assertions.assertEquals("", element.getAttribute("value"));
    Assertions.assertNull(element.getDomAttribute("value"));
    Assertions.assertEquals("", element.getDomProperty("value"));

    element.sendKeys("tomsmith");

    Assertions.assertEquals("tomsmith", element.getAttribute("value"));
    Assertions.assertNull(element.getDomAttribute("value"));
    Assertions.assertEquals("tomsmith", element.getDomProperty("value"));
  }

  @DisplayName("getDomAttribute is what is in the DOM, getDomProperty may includes parsing")
  @Test
  public void urlValues() {
    driver.navigate().to(BASE_URL + "/");
    WebElement element = driver.findElement(By.linkText("A/B Testing"));

    Assertions.assertEquals(BASE_URL + "/abtest", element.getDomProperty("href"));
    Assertions.assertEquals("/abtest", element.getDomAttribute("href"));
  }

  @DisplayName("getDomProperty is case sensitive, getDomAttribute is not")
  @Test
  public void caseSensitivity() {
    driver.navigate().to(BASE_URL + "/login");
    WebElement element = driver.findElement(By.name("username"));

    Assertions.assertEquals("username", element.getDomAttribute("nAme"));
    Assertions.assertNull(element.getDomProperty("nAme"));
  }

  @DisplayName("property className is equivalent to attribute class")
  @Test
  public void className() {
    driver.navigate().to(BASE_URL + "/login");
    WebElement element = driver.findElement(By.cssSelector("button[type='submit']"));

    Assertions.assertEquals("radius", element.getDomProperty("className"));
    Assertions.assertEquals("radius", element.getDomAttribute("class"));
  }
}
