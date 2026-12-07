package com.company.docai.view.about;

import com.company.docai.DocAiApplication;
import com.company.docai.test_support.EmployeeUiTestAuthenticator;
import com.company.docai.test_support.TestMenus;
import com.company.docai.view.about.AboutLinks.Section;
import com.company.docai.view.main.MainView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.AnchorTarget;
import com.vaadin.flow.component.icon.FontIcon;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.shared.Tooltip;
import io.jmix.core.CoreProperties;
import io.jmix.core.Messages;
import io.jmix.core.security.ClientDetails;
import io.jmix.core.security.CurrentAuthentication;
import io.jmix.flowui.ViewNavigators;
import io.jmix.flowui.component.main.JmixListMenu;
import io.jmix.flowui.kit.component.main.ListMenu;
import io.jmix.flowui.kit.icon.JmixFontIcon;
import io.jmix.flowui.testassist.FlowuiTestAssistConfiguration;
import io.jmix.flowui.testassist.UiTest;
import io.jmix.flowui.testassist.UiTestUtils;
import io.jmix.flowui.view.View;
import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * The About page as an employee sees it: its item in the main menu, the version of Jmix from the build, and the links
 * of the catalog in the language of the user with their texts and icons. RoleViewAccessTest holds the access of the
 * roles, since the navigation of a UI test does not check it.
 */
@UiTest(authenticator = EmployeeUiTestAuthenticator.class, initialView = MainView.class)
@SpringBootTest(classes = {DocAiApplication.class, FlowuiTestAssistConfiguration.class})
class AboutViewTest {

    private static final String GROUP = "com.company.docai.view.about";

    @Autowired
    private ViewNavigators viewNavigators;

    @Autowired
    private CurrentAuthentication currentAuthentication;

    @Autowired
    private BuildProperties buildProperties;

    @Autowired
    private Messages messages;

    @Autowired
    private CoreProperties coreProperties;

    @Test
    void anEmployeeFindsThePageLastInTheMainMenuAndOpensIt() {
        JmixListMenu menu = TestMenus.listMenu("menu");

        assertThat(menu.getMenuItems())
                .filteredOn(ListMenu.MenuItem::isVisible)
                .extracting(ListMenu.MenuItem::getId)
                .endsWith("AboutView");

        viewNavigators.view(UiTestUtils.getCurrentView(), AboutView.class)
                .navigate();

        View<?> view = UiTestUtils.getCurrentView();
        assertThat(view).isInstanceOf(AboutView.class);
    }

    @Test
    void theBadgeOfJmixNamesTheVersionThatTheBuildWritesDown() {
        String jmixVersion = buildProperties.get("jmixVersion");

        AboutView view = open(Locale.ENGLISH);
        Badge jmixBadge = UiTestUtils.getComponent(view, "jmixBadge");

        // build.gradle adds the version of the BOM to the build information that the Jmix plugin writes
        assertThat(jmixVersion)
                .isNotNull()
                .matches("\\d+\\.\\d+\\.\\d+.*");

        assertThat(jmixBadge.getText()).isEqualTo(messages.formatMessage(GROUP, "jmixBadge.text", jmixVersion));
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "ru", "de", "es", "it"})
    void theRowsShowTheLinksOfTheCatalogWithTheirIconsAndDescriptionsAndOpenThemInANewTab(String language) {
        Locale locale = Locale.forLanguageTag(language);

        AboutView view = open(locale);

        assertThat(shownRows(view, "jmixLinks")).containsExactlyElementsOf(expectedRows(Section.JMIX, locale));
        assertThat(shownRows(view, "learnLinks")).containsExactlyElementsOf(expectedRows(Section.LEARN, locale));
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "ru"})
    void theCardOfDocAiLinksToItsSourceCodeWithTheLogoOfGithub(String language) {
        Locale locale = Locale.forLanguageTag(language);

        AboutView view = open(locale);

        List<Tuple> expected = AboutLinks.urlsOf(Section.DOCAI, locale)
                .entrySet()
                .stream()
                .map(link -> tuple(link.getValue(),
                        AnchorTarget.BLANK,
                        messages.getMessage(GROUP, "link." + link.getKey().id(), locale),
                        describe(link.getKey().icon().create())))
                .toList();

        assertThat(children(UiTestUtils.getComponent(view, "docaiLinks"), Anchor.class))
                .extracting(Anchor::getHref,
                        Anchor::getTargetValue,
                        anchor -> anchor.getElement().getTextRecursively(),
                        anchor -> describe(children(anchor, Component.class).getFirst()))
                .containsExactlyElementsOf(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "ru"})
    void aSocialIconIsALinkWithoutTextThatTheScreenReaderAndTheTooltipName(String language) {
        Locale locale = Locale.forLanguageTag(language);

        AboutView view = open(locale);

        List<Tuple> expected = AboutLinks.urlsOf(Section.SOCIAL, locale)
                .entrySet()
                .stream()
                .map(link -> {
                    String name = messages.getMessage(GROUP, "link." + link.getKey().id(), locale);

                    return tuple(link.getValue(), AnchorTarget.BLANK, "", Optional.of(name), name,
                            List.of(describe(link.getKey().icon().create())));
                })
                .toList();

        assertThat(children(UiTestUtils.getComponent(view, "socialLinks"), Anchor.class))
                .extracting(Anchor::getHref,
                        Anchor::getTargetValue,
                        anchor -> anchor.getElement().getTextRecursively(),
                        Anchor::getAriaLabel,
                        anchor -> Tooltip.forComponent(anchor).getText(),
                        anchor -> children(anchor, Component.class)
                                .stream()
                                .map(AboutViewTest::describe)
                                .toList())
                .containsExactlyElementsOf(expected);
    }

    @Test
    void everyLinkOfTheCatalogHasItsTextsInEveryLanguage() {
        for (Locale locale : coreProperties.getAvailableLocales()) {
            assertThat(AboutLinks.ALL)
                    .as("the texts of the links in %s", locale)
                    .extracting(link -> messages.findMessage(GROUP, "link." + link.id(), locale))
                    .doesNotContainNull();

            assertThat(AboutLinks.ALL)
                    .as("the descriptions of the rows in %s", locale)
                    .filteredOn(link -> link.section() == Section.JMIX || link.section() == Section.LEARN)
                    .extracting(link -> messages.findMessage(GROUP, "link." + link.id() + ".description", locale))
                    .doesNotContainNull();
        }
    }

    private AboutView open(Locale locale) {
        ((AbstractAuthenticationToken) currentAuthentication.getAuthentication()).setDetails(ClientDetails.builder()
                .locale(locale)
                .build());

        viewNavigators.view(UiTestUtils.getCurrentView(), AboutView.class)
                .navigate();

        return UiTestUtils.getCurrentView();
    }

    private List<Tuple> expectedRows(Section section, Locale locale) {
        return AboutLinks.urlsOf(section, locale)
                .entrySet()
                .stream()
                .map(link -> tuple(link.getValue(),
                        AnchorTarget.BLANK,
                        messages.getMessage(GROUP, "link." + link.getKey().id(), locale),
                        messages.getMessage(GROUP, "link." + link.getKey().id() + ".description", locale),
                        describe(link.getKey().icon().create()),
                        true,
                        describe(JmixFontIcon.ARROW_RIGHT.create()),
                        true))
                .toList();
    }

    private static List<Tuple> shownRows(AboutView view, String box) {
        return children(UiTestUtils.getComponent(view, box), Component.class)
                .stream()
                .map(row -> children(row, Anchor.class).getFirst())
                .map(link -> tuple(link.getHref(),
                        link.getTargetValue(),
                        withClass(link, "card-row-name").getElement().getText(),
                        withClass(link, "about-link-description").getElement().getText(),
                        describe(children(withClass(link, "about-link-tile"), Component.class).getFirst()),
                        "true".equals(withClass(link, "about-link-tile").getElement().getAttribute("aria-hidden")),
                        describe(withClass(link, "about-row-external")),
                        "true".equals(withClass(link, "about-row-external").getElement().getAttribute("aria-hidden"))))
                .toList();
    }

    private static String describe(Component icon) {
        return switch (icon) {
            case FontIcon font -> "font " + String.join(" ", font.getIconClassNames());
            case SvgIcon svg -> "svg " + svg.getSrc() + "#" + svg.getSymbol();
            default -> icon.getClass().getName();
        };
    }

    private static Component withClass(Component root, String className) {
        return descendants(root)
                .filter(component -> component.getElement().getClassList().contains(className))
                .findFirst()
                .orElseThrow();
    }

    private static Stream<Component> descendants(Component root) {
        return root.getChildren()
                .flatMap(child -> Stream.concat(Stream.of(child), descendants(child)));
    }

    private static <T extends Component> List<T> children(Component parent, Class<T> type) {
        return parent.getChildren()
                .map(type::cast)
                .toList();
    }
}
