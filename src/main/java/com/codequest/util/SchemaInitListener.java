package com.codequest.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

/** Creates tables and seed missions on startup (statements are idempotent). */
@WebListener
public class SchemaInitListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent e) {
        try (InputStream in = getClass().getResourceAsStream("/schema.sql");
             Connection c = DBConnection.getConnection();
             Statement st = c.createStatement()) {
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String part : sql.split(";\\s*\\r?\\n")) {
                String s = part.trim();
                if (s.endsWith(";")) s = s.substring(0, s.length() - 1);
                if (!s.isEmpty()) st.execute(s);
            }
        } catch (Exception ex) {
            e.getServletContext().log("Schema init failed", ex);
        }
    }
}
