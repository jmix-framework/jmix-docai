package com.company.docai.view.about;

import com.company.docai.view.about.AboutLinks.Link;
import com.company.docai.view.about.AboutLinks.Section;
import com.company.docai.view.about.AboutLinks.SocialIcon;
import io.jmix.flowui.kit.icon.JmixFontIcon;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.Assertions.tuple;

/**
 * The catalog of the links of the About page: the addresses of every language, where de, es and it match en and only
 * ru differs, the icon of every link, and the rules that pick the addresses.
 */
class AboutLinksTest {

    private static final String UTM = "?utm_source=aboutdocai&utm_medium=aboutdocai&utm_campaign=docai";
    private static final Locale RUSSIAN = Locale.forLanguageTag("ru");

    @ParameterizedTest
    @ValueSource(strings = {"en", "de", "es", "it", "fr"})
    void everyLanguageButRussianShowsTheAddressesOfJmixIoInTheOrderOfThePage(String language) {
        // fr has no addresses of its own, so it shows what a language added later shows
        Locale locale = Locale.forLanguageTag(language);

        assertThat(urls(Section.DOCAI, locale)).containsExactly(
                entry("docaiSource", "https://github.com/jmix-framework/jmix-docai"));
        assertThat(urls(Section.JMIX, locale)).containsExactly(
                entry("website", "https://www.jmix.io/" + UTM),
                entry("jmixGithub", "https://github.com/jmix-framework/jmix"),
                entry("forum", "https://forum.jmix.io/" + UTM),
                entry("blog", "https://www.jmix.io/blog/" + UTM));
        assertThat(urls(Section.SOCIAL, locale)).containsExactly(
                entry("youtube", "https://www.youtube.com/@JmixPlatform/"),
                entry("linkedin", "https://www.linkedin.com/company/jmix-platform/"),
                entry("facebook", "https://www.facebook.com/JmixPlatform"),
                entry("x", "https://x.com/JmixPlatform"));
        assertThat(urls(Section.LEARN, locale)).containsExactly(
                entry("aiAssistant", "https://ai-assistant.jmix.io/" + UTM),
                entry("documentation", "https://docs.jmix.io/jmix/intro.html" + UTM),
                entry("concepts", "https://docs.jmix.io/jmix/concepts/index.html" + UTM),
                entry("introCourse", "https://www.udemy.com/course/rapid-application-development-with-jmix/"),
                entry("uiCourse",
                        "https://www.udemy.com/course/frontend-with-java-and-jmix/?referralCode=FCE0EA245FF7F448C414"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ru", "ru-RU"})
    void russianShowsTheAddressesOfJmixRuAndItsOwnSocialNetworksWhateverTheCountry(String tag) {
        Locale locale = Locale.forLanguageTag(tag);

        assertThat(urls(Section.DOCAI, locale)).containsExactly(
                entry("docaiSource", "https://github.com/jmix-framework/jmix-docai"));
        assertThat(urls(Section.JMIX, locale)).containsExactly(
                entry("website", "https://www.jmix.ru/" + UTM),
                entry("jmixGithub", "https://github.com/jmix-framework/jmix"),
                entry("forum", "https://forum.jmix.ru/" + UTM),
                entry("blog", "https://www.jmix.ru/blog/" + UTM));
        assertThat(urls(Section.SOCIAL, locale)).containsExactly(
                entry("vk", "https://vk.com/jmixplatform"),
                entry("telegram", "https://t.me/jmixplatform"),
                entry("max", "https://max.ru/join/S-xjLW3gxcCaPMao3gjVFMLAcfCCf-BpemKwXiIrH5Q"),
                entry("youtube", "https://www.youtube.com/@jmixru"));
        assertThat(urls(Section.LEARN, locale)).containsExactly(
                entry("aiAssistant", "https://ai-assistant.jmix.ru/" + UTM),
                entry("documentation", "https://docs.jmix.ru/jmix/intro.html" + UTM),
                entry("concepts", "https://docs.jmix.ru/jmix/concepts/index.html" + UTM),
                entry("introCourse", "https://stepik.org/course/190140/promo"));
    }

    @Test
    void everyLinkHasItsIconAndBothRepositoriesShowTheLogoOfGithub() {
        assertThat(AboutLinks.ALL)
                .extracting(Link::id, Link::icon)
                .containsExactly(
                        tuple("docaiSource", SocialIcon.GITHUB),
                        tuple("website", JmixFontIcon.GLOBE),
                        tuple("jmixGithub", SocialIcon.GITHUB),
                        tuple("forum", JmixFontIcon.COMMENTS),
                        tuple("blog", JmixFontIcon.NEWSPAPER),
                        tuple("vk", SocialIcon.VK),
                        tuple("telegram", SocialIcon.TELEGRAM),
                        tuple("max", SocialIcon.MAX),
                        tuple("youtube", SocialIcon.YOUTUBE),
                        tuple("linkedin", SocialIcon.LINKEDIN),
                        tuple("facebook", SocialIcon.FACEBOOK),
                        tuple("x", SocialIcon.X),
                        tuple("aiAssistant", JmixFontIcon.MAGIC),
                        tuple("documentation", JmixFontIcon.OPEN_BOOK),
                        tuple("concepts", JmixFontIcon.LIGHTBULB),
                        tuple("introCourse", JmixFontIcon.ACADEMY_CAP),
                        tuple("uiCourse", JmixFontIcon.DESKTOP));
    }

    @Test
    void aLinkTakesTheAddressOfTheLanguageOrTheDefaultOneAndKeepsToItsLanguages() {
        Link everywhere = Link.of("everywhere", Section.JMIX, JmixFontIcon.GLOBE, "https://example.com/")
                .withUrl("ru", "https://example.ru/");

        Link onlyRussian = Link.of("onlyRussian", Section.SOCIAL, SocialIcon.VK, "https://example.ru/social")
                .onlyIn("ru");

        Link notRussian = Link.of("notRussian", Section.SOCIAL, SocialIcon.X, "https://example.com/social")
                .notIn("ru");

        assertThat(everywhere.urlFor(RUSSIAN)).contains("https://example.ru/");
        assertThat(everywhere.urlFor(Locale.GERMAN)).contains("https://example.com/");
        assertThat(onlyRussian.urlFor(RUSSIAN)).contains("https://example.ru/social");
        assertThat(onlyRussian.urlFor(Locale.ENGLISH)).isEmpty();
        assertThat(notRussian.urlFor(RUSSIAN)).isEmpty();
        assertThat(notRussian.urlFor(Locale.ENGLISH)).contains("https://example.com/social");
    }

    @Test
    void aSecondCallAddsItsLanguagesToThoseNamedBefore() {
        Link shown = Link.of("social", Section.SOCIAL, SocialIcon.VK, "https://example.com/social")
                .onlyIn("ru")
                .onlyIn("be");
        Link hidden = Link.of("social", Section.SOCIAL, SocialIcon.X, "https://example.com/social")
                .notIn("ru")
                .notIn("be");

        assertThat(shown.urlFor(RUSSIAN)).isPresent();
        assertThat(shown.urlFor(Locale.forLanguageTag("be"))).isPresent();
        assertThat(hidden.urlFor(RUSSIAN)).isEmpty();
        assertThat(hidden.urlFor(Locale.forLanguageTag("be"))).isEmpty();
    }

    @Test
    void theIdsAreUniqueSinceTheyNameTheTexts() {
        assertThat(AboutLinks.ALL)
                .extracting(Link::id)
                .doesNotHaveDuplicates();
    }

    @Test
    void theSpriteHasASymbolWithItsOwnViewBoxForEveryLogo() throws IOException {
        String sprite = new ClassPathResource("META-INF/resources/" + AboutLinks.SOCIAL_ICONS)
                .getContentAsString(StandardCharsets.UTF_8);

        assertThat(SocialIcon.values())
                .extracting(SocialIcon::symbol)
                .allSatisfy(symbol -> assertThat(sprite)
                        .containsPattern("<symbol id=\"" + symbol + "\" viewBox=\"[^\"]+\">"));
    }

    private static Map<String, String> urls(Section section, Locale locale) {
        Map<String, String> urls = new LinkedHashMap<>();
        AboutLinks.urlsOf(section, locale)
                .forEach((link, url) -> urls.put(link.id(), url));

        return urls;
    }
}
