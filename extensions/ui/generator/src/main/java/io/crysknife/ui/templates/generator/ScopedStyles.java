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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;

/**
 * Marks template roots for {@code @Templated(scoped = true)}: every root gets {@value #ROOT}, the
 * lower bound of every scoped widget; a scoped bean's root gets its scope attribute
 * ({@code data-ck-<id>}). The direct element children of its data-field elements get
 * {@code data-ck-<id>-in}: a nested wrapper widget may take them in, and the lower bound lets them
 * stay in this bean's scope. It is a separate attribute because a data-field element may itself be
 * a placeholder whose attributes are copied onto a nested root, which must not become a second
 * scope root.
 */
final class ScopedStyles {

    static final String ROOT = "data-ck-root";

    private static final String RESERVED = "The template root of %s already has the attribute %s, "
            + "which Crysknife reserves to scope template stylesheets; remove it";

    private final Elements elements;
    private final TemplateMessages messages;

    ScopedStyles(Elements elements, TemplateMessages messages) {
        this.elements = elements;
        this.messages = messages;
    }

    /** The attribute of this bean's markup that a nested wrapper may take in. */
    static String inAttribute(String scopeAttribute) {
        return scopeAttribute + "-in";
    }

    /** {@code data-ck-} and the first 8 hex digits of the SHA-256 of the bean's binary name. */
    static String scopeAttribute(Elements elements, TypeElement bean) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(
                    elements.getBinaryName(bean).toString().getBytes(StandardCharsets.UTF_8));
            return "data-ck-" + HexFormat.of().formatHex(hash).substring(0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    void stamp(TypeElement bean, boolean scoped, org.jsoup.nodes.Element root) {
        mark(bean, root, ROOT);
        if (!scoped) {
            return;
        }
        String scope = scopeAttribute(elements, bean);
        mark(bean, root, scope);
        for (org.jsoup.nodes.Element dataField : root.select("[data-field]")) {
            for (org.jsoup.nodes.Element child : dataField.children()) {
                child.attr(inAttribute(scope), "");
            }
        }
    }

    private void mark(TypeElement bean, org.jsoup.nodes.Element root, String attribute) {
        if (root.hasAttr(attribute)) {
            throw messages.abort(bean, RESERVED, bean.getQualifiedName(), attribute);
        }
        root.attr(attribute, "");
    }
}
