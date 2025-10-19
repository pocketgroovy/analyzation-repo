package jp.cloudcasting.bijin.portal.interceptor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoggingInterceptorTest {

    @Test
    void formatTimeTest() {
        assertEquals("0ms", LoggingInterceptor.formatTime(0));
        assertEquals("2s 548ms", LoggingInterceptor.formatTime(2548));
        assertEquals("1m 0s 0ms", LoggingInterceptor.formatTime(60000));
        assertEquals("12m 0s 10ms", LoggingInterceptor.formatTime(720010));
    }
}
