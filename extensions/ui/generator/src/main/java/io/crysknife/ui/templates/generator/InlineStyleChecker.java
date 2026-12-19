/*
 * Copyright © 2023 Treblereel
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package io.crysknife.ui.templates.generator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.lang.model.element.TypeElement;

import io.crysknife.ApplicationProcessor;
import io.crysknife.generator.context.IOCContext;

/**
 * Reports inline styles of a template ({@code style} attributes and {@code <style>} elements).
 * Under a {@code style-src} Content Security Policy without {@code 'unsafe-inline'} each is a
 * violation, reported on every render: {@code <style>} elements are blocked, and so are
 * {@code style} attributes in some browsers (Chrome applies those of a template, imported from a
 * {@code <template>} element, but still reports them). Template stylesheets, installed as adopted
 * stylesheets, are no violation.
 */
final class InlineStyleChecker {

    enum Mode {
        WARN, ERROR, IGNORE
    }

    /** How many inline styles a report names before it stops listing them. */
    private static final int LISTED = 3;

    private static final String MESSAGE = "%s has %s (%s): under a style-src Content Security "
            + "Policy without 'unsafe-inline' each is a violation, and <style> elements (style "
            + "attributes too, depending on the browser) are blocked; move them into the template "
            + "stylesheet, or "
            + "pass -A" + ApplicationProcessor.INLINE_STYLES_OPTION + "=ignore";

    private static final String INVALID_MODE = "Invalid -A"
            + ApplicationProcessor.INLINE_STYLES_OPTION + " '%s': expected warn, error or ignore";

    private final IOCContext iocContext;
    private final TemplateMessages messages;

    InlineStyleChecker(IOCContext iocContext, TemplateMessages messages) {
        this.iocContext = iocContext;
        this.messages = messages;
    }

    void check(TypeElement type, org.jsoup.nodes.Element root, String templateName) {
        Mode mode = mode(type);
        if (mode == Mode.IGNORE) {
            return;
        }
        List<String> found = new ArrayList<>();
        for (org.jsoup.nodes.Element element : root.getAllElements()) {
            if (element.hasAttr("style")) {
                found.add("style attribute of " + describe(element));
            }
            if ("style".equals(element.normalName())) {
                found.add("<style> element");
            }
        }
        if (found.isEmpty()) {
            return;
        }
        String count = found.size() == 1 ? "1 inline style" : found.size() + " inline styles";
        String listed = String.join(", ", found.subList(0, Math.min(LISTED, found.size())))
                + (found.size() > LISTED ? ", ..." : "");
        if (mode == Mode.ERROR) {
            throw messages.abort(type, MESSAGE, templateName, count, listed);
        }
        messages.warning(type, MESSAGE, templateName, count, listed);
    }

    private Mode mode(TypeElement type) {
        String option = iocContext.getGenerationContext().getProcessingEnvironment().getOptions()
                .get(ApplicationProcessor.INLINE_STYLES_OPTION);
        if (option == null) {
            return Mode.WARN;
        }
        try {
            return Mode.valueOf(option.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw messages.abort(type, INVALID_MODE, option);
        }
    }

    /** The tag with the first of its data-field, id or class attributes, e.g. {@code <p id="x">}. */
    private static String describe(org.jsoup.nodes.Element element) {
        for (String name : new String[] {"data-field", "id", "class"}) {
            if (element.hasAttr(name)) {
                return "<" + element.normalName() + " " + name + "=\"" + element.attr(name) + "\">";
            }
        }
        return "<" + element.normalName() + ">";
    }
}
