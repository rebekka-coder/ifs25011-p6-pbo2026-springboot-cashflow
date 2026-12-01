package org.delcom.ifs25011p6pbo2026springbootcashflow.framework.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class CacheControlFilterTest {

    private final CacheControlFilter filter = new CacheControlFilter();

    @Test
    void nonBuildRequestPassesThroughWithoutModifyingCacheControl() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/login");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertThat(response.getHeader("Cache-Control")).isNull();
        assertThat(chain.getRequest()).isSameAs(request);
    }

    @Test
    void buildRequestSetsLongCacheAndBlocksCacheHeaderOverrides() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/VAADIN/build/index-abc.js");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> {
            HttpServletResponse wrapped = (HttpServletResponse) res;
            wrapped.setHeader("Cache-Control", "no-store");
            wrapped.addHeader("Expires", "0");
            wrapped.setDateHeader("Cache-Control", 1000L);
            wrapped.addDateHeader("Expires", 2000L);

            wrapped.setHeader("X-Custom", "one");
            wrapped.addHeader("X-Extra", "two");
            wrapped.setDateHeader("Last-Modified", 3000L);
            wrapped.addDateHeader("X-Date", 4000L);
        };

        filter.doFilter(request, response, chain);

        assertThat(response.getHeader("Cache-Control")).isEqualTo("public, max-age=31536000, immutable");
        assertThat(response.getHeader("Expires")).isNull();
        assertThat(response.getHeader("X-Custom")).isEqualTo("one");
        assertThat(response.getHeader("X-Extra")).isEqualTo("two");
        assertThat(response.getHeader("Last-Modified")).isNotNull();
        assertThat(response.getHeader("X-Date")).isNotNull();
    }
}
