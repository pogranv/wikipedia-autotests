package tests.web;

import base.BaseWebTest;
import base.Config;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.web.WikiArticlePage;
import pages.web.WikiHomePage;

public class WikipediaWebTest extends BaseWebTest {

    @Test
    public void homePageShowsSearch() {
        WikiHomePage home = openHome();

        Assert.assertTrue(driver.getTitle().contains("Wikipedia"), driver.getTitle());
        Assert.assertTrue(home.isSearchVisible());
    }

    @Test
    public void englishLinkOpensEnglishWikipedia() {
        WikiHomePage home = openHome();
        home.openEnglish();

        Assert.assertTrue(driver.getCurrentUrl().contains("en.wikipedia.org"), driver.getCurrentUrl());
        Assert.assertTrue(driver.getTitle().contains("Wikipedia"), driver.getTitle());
        Assert.assertTrue(new WikiArticlePage(driver).isContentVisible());
    }

    @DataProvider(name = "articles")
    public Object[][] articles() {
        return new Object[][]{
                {"Selenium (software)"},
                {"Java (programming language)"}
        };
    }

    @Test(dataProvider = "articles")
    public void searchOpensArticleWithExpectedHeading(String title) {
        WikiHomePage home = openHome();
        home.search(title);

        Assert.assertEquals(new WikiArticlePage(driver).heading(), title);
    }

    @Test
    public void openedArticleShowsContent() {
        WikiHomePage home = openHome();
        home.search("Selenium (software)");

        WikiArticlePage article = new WikiArticlePage(driver);
        Assert.assertEquals(article.heading(), "Selenium (software)");
        Assert.assertTrue(article.isContentVisible());
    }

    private WikiHomePage openHome() {
        WikiHomePage home = new WikiHomePage(driver);
        home.open(Config.get("web.baseUrl"));
        return home;
    }
}
