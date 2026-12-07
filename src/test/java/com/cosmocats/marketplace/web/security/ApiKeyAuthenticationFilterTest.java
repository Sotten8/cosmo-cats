package com.cosmocats.marketplace.web.security;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ApiKeyAuthenticationFilterTest {

    private static final String OLD_KEY = "old-report-key";
    private static final String NEW_KEY = "new-report-key";
    private static final List<String> HASHES = List.of(
            "950190fed22ad317da5ddd47a05d1924e501c1bcb82baa5c4cf960f286f87c25",
            "4488f9cc137a75bce86545d0f1b42e1f1eaa94388db7dfea654649017a6b59d3");

    private final AuthenticationEntryPoint entryPoint = mock(AuthenticationEntryPoint.class);
    private final FilterChain chain = mock(FilterChain.class);
    private final ApiKeyAuthenticationFilter filter = new ApiKeyAuthenticationFilter(HASHES, entryPoint);
    private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/reports/x");
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private void assertRejected() throws Exception {
        verify(entryPoint).commence(eq(request), eq(response), any(AuthenticationException.class));
        verifyNoInteractions(chain);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void rejectsRequestWithoutKey() throws Exception {
        filter.doFilter(request, response, chain);

        assertRejected();
    }

    @Test
    void rejectsBlankKey() throws Exception {
        request.addHeader(ApiKeyAuthenticationFilter.HEADER, "   ");

        filter.doFilter(request, response, chain);

        assertRejected();
    }

    @Test
    void rejectsUnknownKey() throws Exception {
        request.addHeader(ApiKeyAuthenticationFilter.HEADER, "guessed-key");

        filter.doFilter(request, response, chain);

        assertRejected();
    }

    @Test
    void validKeyAuthenticatesAsServiceAndContinues() throws Exception {
        AtomicReference<Authentication> seen = new AtomicReference<>();
        FilterChain capturing = (req, res) -> seen.set(SecurityContextHolder.getContext().getAuthentication());
        request.addHeader(ApiKeyAuthenticationFilter.HEADER, NEW_KEY);

        filter.doFilter(request, response, capturing);

        assertThat(seen.get().isAuthenticated()).isTrue();
        assertThat(seen.get().getName()).isEqualTo("api-client");
        assertThat(seen.get().getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_SERVICE");
        verifyNoInteractions(entryPoint);
    }

    @Test
    void oldAndNewKeysAreBothAcceptedDuringRotation() throws Exception {
        for (String key : List.of(OLD_KEY, NEW_KEY)) {
            MockHttpServletRequest rotated = new MockHttpServletRequest("GET", "/api/v1/reports/x");
            rotated.addHeader(ApiKeyAuthenticationFilter.HEADER, key);

            filter.doFilter(rotated, new MockHttpServletResponse(), chain);
        }

        verify(chain, times(2)).doFilter(any(), any());
        verifyNoInteractions(entryPoint);
    }
}
