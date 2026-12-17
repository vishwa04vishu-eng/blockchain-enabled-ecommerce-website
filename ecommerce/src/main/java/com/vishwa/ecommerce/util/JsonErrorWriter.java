package com.vishwa.ecommerce.util;

import java.io.IOException;
import java.time.LocalDateTime;

import jakarta.servlet.http.HttpServletResponse;

public final class JsonErrorWriter {

    private JsonErrorWriter() {
    }

    // Only call this with fixed messages (no user input), so no JSON escaping is needed
    public static void write(HttpServletResponse response, int status, String error, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        String body = String.format(
                "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"message\":\"%s\",\"details\":null}",
                LocalDateTime.now(), status, error, message);
        response.getWriter().write(body);
    }
}