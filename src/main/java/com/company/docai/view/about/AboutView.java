package com.company.docai.view.about;

import com.company.docai.view.about.AboutLinks.Link;
import com.company.docai.view.about.AboutLinks.Section;
import com.company.docai.view.main.MainView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.AnchorTarget;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.shared.Tooltip;
import com.vaadin.flow.router.Route;
import io.jmix.core.security.CurrentAuthentication;
import io.jmix.flowui.UiComponents;
import io.jmix.flowui.icon.Icons;
import io.jmix.flowui.kit.icon.JmixFontIcon;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;

import java.util.Locale;

/**
 * The About page: what DocAI is, the version of Jmix it is built with, and the links to Jmix and to learning it, which
 * follow the language of the user.
 */
@Route(value = "about", layout = MainView.class)
@ViewController(id = "AboutView")
@ViewDescriptor(path = "about-view.xml")
public class AboutView extends StandardView {

    @ViewComponent
    private Badge jmixBadge;
    @ViewComponent
    private Div docaiLinks;
    @ViewComponent
    private Div socialLinks;
    @ViewComponent
    private VerticalLayout jmixLinks;
    @ViewComponent
    private VerticalLayout learnLinks;
    @ViewComponent
    private MessageBundle messageBundle;

    @Autowired
    private BuildProperties buildProperties;
    @Autowired
    private CurrentAuthentication currentAuthentication;
    @Autowired
    private UiComponents uiComponents;
    @Autowired
    private Icons icons;

    @Subscribe
    public void onInit(final InitEvent event) {
        jmixBadge.setText(messageBundle.formatMessage("jmixBadge.text", buildProperties.get("jmixVersion")));

        Locale locale = currentAuthentication.getLocale();

        AboutLinks.urlsOf(Section.DOCAI, locale)
                .forEach((link, url) -> docaiLinks.add(action(link, url)));

        AboutLinks.urlsOf(Section.SOCIAL, locale)
                .forEach((link, url) -> socialLinks.add(socialLink(link, url)));

        AboutLinks.urlsOf(Section.JMIX, locale)
                .forEach((link, url) -> jmixLinks.add(row(link, url)));

        AboutLinks.urlsOf(Section.LEARN, locale)
                .forEach((link, url) -> learnLinks.add(row(link, url)));
    }

    private Anchor action(Link link, String url) {
        Span name = uiComponents.create(Span.class);
        name.setText(messageBundle.getMessage("link." + link.id()));

        Anchor action = uiComponents.create(Anchor.class);
        action.addClassName("about-action");
        action.setHref(url);
        action.setTarget(AnchorTarget.BLANK);
        action.add(link.icon().create(), name);

        return action;
    }

    private Anchor socialLink(Link link, String url) {
        String name = messageBundle.getMessage("link." + link.id());

        Anchor anchor = uiComponents.create(Anchor.class);
        anchor.addClassName("about-social-link");
        anchor.setHref(url);
        anchor.setTarget(AnchorTarget.BLANK);
        anchor.setAriaLabel(name);
        anchor.add(link.icon().create());

        Tooltip.forComponent(anchor)
                .setText(name);

        return anchor;
    }

    private Div row(Link link, String url) {
        Span tile = uiComponents.create(Span.class);
        tile.addClassNames("about-link-tile", "aura-accent-surface-solid");
        tile.getElement().setAttribute("aria-hidden", "true");
        tile.add(link.icon().create());

        Span title = uiComponents.create(Span.class);
        title.addClassName("card-row-name");
        title.setText(messageBundle.getMessage("link." + link.id()));

        Span description = uiComponents.create(Span.class);
        description.addClassName("about-link-description");
        description.setText(messageBundle.getMessage("link." + link.id() + ".description"));

        Span texts = uiComponents.create(Span.class);
        texts.addClassName("about-link-texts");
        texts.add(title, description);

        Component arrow = icons.get(JmixFontIcon.ARROW_RIGHT);
        arrow.addClassName("about-row-external");
        arrow.getElement().setAttribute("aria-hidden", "true");

        Anchor open = uiComponents.create(Anchor.class);
        open.addClassNames("card-row-open", "about-link");
        open.setHref(url);
        open.setTarget(AnchorTarget.BLANK);
        open.add(tile, texts, arrow);

        Div row = uiComponents.create(Div.class);
        row.addClassName("card-row");
        row.add(open);

        return row;
    }
}
