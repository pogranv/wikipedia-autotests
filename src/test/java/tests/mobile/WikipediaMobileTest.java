package tests.mobile;

import base.BaseMobileTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.mobile.ArticlePage;
import pages.mobile.MainPage;
import pages.mobile.SearchPage;

public class WikipediaMobileTest extends BaseMobileTest {

    private static final String ARTICLE = "Selenium (software)";

    @Test
    public void mainScreenShowsHomeAndSearch() {
        MainPage main = openHome();

        Assert.assertTrue(main.isHomeVisible());
        Assert.assertTrue(main.isSearchTabVisible());
    }

    @Test
    public void searchOpensArticleWithExpectedHeading() {
        openHome();
        new SearchPage(driver).openArticle(ARTICLE);

        Assert.assertEquals(new ArticlePage(driver).heading(), ARTICLE);
    }

    @Test
    public void articleScrollsToReferences() {
        openHome();
        new SearchPage(driver).openArticle(ARTICLE);

        Assert.assertEquals(new ArticlePage(driver).scrollToReferences(), "References");
    }

    private MainPage openHome() {
        MainPage main = new MainPage(driver);
        main.waitUntilHome();
        return main;
    }
}
