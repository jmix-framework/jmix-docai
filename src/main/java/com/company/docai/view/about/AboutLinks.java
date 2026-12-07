package com.company.docai.view.about;

import com.vaadin.flow.component.icon.SvgIcon;
import io.jmix.flowui.kit.icon.IconFactory;
import io.jmix.flowui.kit.icon.JmixFontIcon;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The links of the About page by the part of the page they stand in, each with its icon, its own addresses and the
 * languages where they differ.
 */
public final class AboutLinks {

    /**
     * The sprite of the logos of the links, relative to the base of the page like the logo of the header.
     */
    public static final String SOCIAL_ICONS = "themes/jmix-docai-aura/images/social-icons.svg";

    private static final String UTM = "?utm_source=aboutdocai&utm_medium=aboutdocai&utm_campaign=docai";

    /**
     * Every link of the page; within a section, the order of the list is the order of the page.
     */
    public static final List<Link> ALL = List.of(
            Link.of("docaiSource", Section.DOCAI, SocialIcon.GITHUB, "https://github.com/jmix-framework/jmix-docai"),
            Link.of("website", Section.JMIX, JmixFontIcon.GLOBE, "https://www.jmix.io/" + UTM)
                    .withUrl("ru", "https://www.jmix.ru/" + UTM),
            Link.of("jmixGithub", Section.JMIX, SocialIcon.GITHUB, "https://github.com/jmix-framework/jmix"),
            Link.of("forum", Section.JMIX, JmixFontIcon.COMMENTS, "https://forum.jmix.io/" + UTM)
                    .withUrl("ru", "https://forum.jmix.ru/" + UTM),
            Link.of("blog", Section.JMIX, JmixFontIcon.NEWSPAPER, "https://www.jmix.io/blog/" + UTM)
                    .withUrl("ru", "https://www.jmix.ru/blog/" + UTM),
            Link.of("vk", Section.SOCIAL, SocialIcon.VK, "https://vk.com/jmixplatform")
                    .onlyIn("ru"),
            Link.of("telegram", Section.SOCIAL, SocialIcon.TELEGRAM, "https://t.me/jmixplatform")
                    .onlyIn("ru"),
            Link.of("max", Section.SOCIAL, SocialIcon.MAX,
                    "https://max.ru/join/S-xjLW3gxcCaPMao3gjVFMLAcfCCf-BpemKwXiIrH5Q")
                    .onlyIn("ru"),
            Link.of("youtube", Section.SOCIAL, SocialIcon.YOUTUBE, "https://www.youtube.com/@JmixPlatform/")
                    .withUrl("ru", "https://www.youtube.com/@jmixru"),
            Link.of("linkedin", Section.SOCIAL, SocialIcon.LINKEDIN, "https://www.linkedin.com/company/jmix-platform/")
                    .notIn("ru"),
            Link.of("facebook", Section.SOCIAL, SocialIcon.FACEBOOK, "https://www.facebook.com/JmixPlatform")
                    .notIn("ru"),
            Link.of("x", Section.SOCIAL, SocialIcon.X, "https://x.com/JmixPlatform")
                    .notIn("ru"),
            Link.of("aiAssistant", Section.LEARN, JmixFontIcon.MAGIC, "https://ai-assistant.jmix.io/" + UTM)
                    .withUrl("ru", "https://ai-assistant.jmix.ru/" + UTM),
            Link.of("documentation", Section.LEARN, JmixFontIcon.OPEN_BOOK,
                    "https://docs.jmix.io/jmix/intro.html" + UTM)
                    .withUrl("ru", "https://docs.jmix.ru/jmix/intro.html" + UTM),
            Link.of("concepts", Section.LEARN, JmixFontIcon.LIGHTBULB,
                    "https://docs.jmix.io/jmix/concepts/index.html" + UTM)
                    .withUrl("ru", "https://docs.jmix.ru/jmix/concepts/index.html" + UTM),
            Link.of("introCourse", Section.LEARN, JmixFontIcon.ACADEMY_CAP,
                    "https://www.udemy.com/course/rapid-application-development-with-jmix/")
                    .withUrl("ru", "https://stepik.org/course/190140/promo"),
            Link.of("uiCourse", Section.LEARN, JmixFontIcon.DESKTOP,
                    "https://www.udemy.com/course/frontend-with-java-and-jmix/?referralCode=FCE0EA245FF7F448C414")
                    .notIn("ru"));

    private AboutLinks() {
    }

    /**
     * Returns the links of the section that the language of the locale shows, with their addresses in their order.
     */
    public static Map<Link, String> urlsOf(Section section, Locale locale) {
        Map<Link, String> urls = new LinkedHashMap<>();

        for (Link link : ALL) {
            if (link.section() == section) {
                link.urlFor(locale)
                        .ifPresent(url -> urls.put(link, url));
            }
        }

        return urls;
    }

    /**
     * The part of the page that shows a link: the actions of DocAI, its row of logos, or a card of rows.
     */
    public enum Section {
        DOCAI,
        SOCIAL,
        JMIX,
        LEARN
    }

    /**
     * A logo of the sprite; the name of the constant in lower case is the id of its symbol.
     */
    public enum SocialIcon implements IconFactory<SvgIcon> {
        GITHUB,
        VK,
        TELEGRAM,
        MAX,
        YOUTUBE,
        LINKEDIN,
        FACEBOOK,
        X;

        /**
         * Returns the id of the symbol of the logo in the sprite.
         */
        public String symbol() {
            return name().toLowerCase(Locale.ROOT);
        }

        @Override
        public SvgIcon create() {
            return new SvgIcon(SOCIAL_ICONS, symbol());
        }
    }

    /**
     * A link of the page.
     *
     * @param id               names the texts {@code link.<id>} of the link
     * @param section          the part of the page the link stands in
     * @param icon             the icon of the link: a font icon of Jmix or a logo of the sprite
     * @param defaultUrl       the address for the languages without their own
     * @param languageUrls     the own addresses of some languages, by the code of the language
     * @param onlyLanguages    the only languages that show the link, or none when every language may show it
     * @param skippedLanguages the languages that do not show the link
     */
    public record Link(String id, Section section, IconFactory<?> icon, String defaultUrl,
                       Map<String, String> languageUrls, Set<String> onlyLanguages, Set<String> skippedLanguages) {

        /**
         * Creates a link with one address for every language.
         */
        public static Link of(String id, Section section, IconFactory<?> icon, String url) {
            return new Link(id, section, icon, url, Map.of(), Set.of(), Set.of());
        }

        /**
         * Returns the link with its own address for the language.
         */
        public Link withUrl(String language, String url) {
            Map<String, String> urls = new HashMap<>(languageUrls);
            urls.put(language, url);

            return new Link(id, section, icon, defaultUrl, Map.copyOf(urls), onlyLanguages, skippedLanguages);
        }

        /**
         * Returns the link that only the languages show, with those named before.
         */
        public Link onlyIn(String... languages) {
            return new Link(id, section, icon, defaultUrl, languageUrls, joined(onlyLanguages, languages),
                    skippedLanguages);
        }

        /**
         * Returns the link that the languages do not show, with those named before.
         */
        public Link notIn(String... languages) {
            return new Link(id, section, icon, defaultUrl, languageUrls, onlyLanguages,
                    joined(skippedLanguages, languages));
        }

        /**
         * Returns the address of the link in the language of the locale, or nothing when the language does not show it.
         */
        public Optional<String> urlFor(Locale locale) {
            String language = locale.getLanguage();
            boolean shown = onlyLanguages.isEmpty() || onlyLanguages.contains(language);

            if (!shown || skippedLanguages.contains(language)) {
                return Optional.empty();
            }

            return Optional.of(languageUrls.getOrDefault(language, defaultUrl));
        }

        private static Set<String> joined(Set<String> named, String... more) {
            Set<String> languages = new HashSet<>(named);
            languages.addAll(List.of(more));

            return Set.copyOf(languages);
        }
    }
}
