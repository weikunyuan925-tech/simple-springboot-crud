
package com.example.crud.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiRateLimitFilterTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * 连续请求指定接口。
     * 每个测试使用独立 IP，避免测试之间的计数相互影响。
     */
    private MvcResult performRequest(String path, String ip)
            throws Exception {

        return mockMvc.perform(
                post(path)
                        .with(request -> {
                            request.setRemoteAddr(ip);
                            return request;
                        })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
        ).andReturn();
    }

    /**
     * REV-01-01
     * 登录接口每个 IP 每分钟最多10次。
     */
    @Test
    @DisplayName("REV-01-01 登录接口超过10次应返回429")
    void loginShouldBeRateLimitedAfterTenRequests() throws Exception {

        String ip = "192.0.2.101";

        for (int i = 0; i < 10; i++) {
            performRequest("/api/auth/login", ip);
        }

        MvcResult result = performRequest("/api/auth/login", ip);


        assertEquals(
                429,
                result.getResponse().getStatus()
        );

        assertEquals(
                "10",
                result.getResponse().getHeader("X-RateLimit-Limit")
        );

        assertEquals(
                "0",
                result.getResponse().getHeader("X-RateLimit-Remaining")
        );

        String retryAfter =
                result.getResponse().getHeader("Retry-After");

        assertNotNull(retryAfter);
        assertTrue(Integer.parseInt(retryAfter) > 0);
    }

    /**
     * REV-01-02
     * 注册接口每个 IP 每分钟最多10次。
     */
    @Test
    @DisplayName("REV-01-02 注册接口超过10次应返回429")
    void registerShouldBeRateLimitedAfterTenRequests() throws Exception {

        String ip = "192.0.2.102";

        for (int i = 0; i < 10; i++) {
            performRequest("/api/auth/register", ip);
        }

        MvcResult result = performRequest("/api/auth/register", ip);

        assertEquals(
                429,
                result.getResponse().getStatus()
        );

        assertEquals(
                "10",
                result.getResponse().getHeader("X-RateLimit-Limit")
        );

        assertEquals(
                "0",
                result.getResponse().getHeader("X-RateLimit-Remaining")
        );

        assertNotNull(
                result.getResponse().getHeader("Retry-After")
        );
    }

    /**
     * REV-01-03
     * 登录和注册必须使用独立的计数器。
     */
    @Test
    @DisplayName("REV-01-03 登录和注册限流计数相互独立")
    void loginAndRegisterShouldHaveIndependentCounters()
            throws Exception {

        String ip = "192.0.2.103";

        // 同一 IP 的登录请求达到10次
        for (int i = 0; i < 10; i++) {
            performRequest("/api/auth/login", ip);
        }

        // 登录达到上限，不应影响注册
        MvcResult registerResult =
                performRequest("/api/auth/register", ip);

        assertNotEquals(
                429,
                registerResult.getResponse().getStatus()
        );

        // 注册自己的第10次请求仍不应被限流
        for (int i = 0; i < 9; i++) {
            performRequest("/api/auth/register", ip);
        }

        // 注册第11次请求应被限流
        MvcResult blockedResult =
                performRequest("/api/auth/register", ip);

        assertEquals(
                429,
                blockedResult.getResponse().getStatus()
        );
    }
}
