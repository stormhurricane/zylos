package com.zylos.backend.core.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.BaseIntegrationTest;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.LocaleResolver;

class LocaleResolutionTest extends BaseIntegrationTest {

    @Autowired
    private LocaleResolver localeResolver;

    @Test
    void shouldResolveEnglish_whenRequestSendsGermanAcceptLanguage() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Accept-Language", "de-DE");

        Locale resolved = localeResolver.resolveLocale(request);

        assertThat(resolved.getLanguage()).isEqualTo("en");
    }

    @Test
    void shouldResolveEnglish_whenRequestHasNoAcceptLanguage() {
        Locale resolved = localeResolver.resolveLocale(new MockHttpServletRequest());

        assertThat(resolved.getLanguage()).isEqualTo("en");
    }
}
