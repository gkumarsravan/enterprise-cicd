package com.enterprise.ems.web;

import com.enterprise.ems.config.DatabaseManager;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.InetAddress;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean dbUp = DatabaseManager.isDatabaseHealthy();
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setStatus(dbUp ? HttpServletResponse.SC_OK : HttpServletResponse.SC_SERVICE_UNAVAILABLE);

        Map<String, Object> status = new LinkedHashMap<>();
        status.put("status", dbUp ? "UP" : "DOWN");
        status.put("database", dbUp ? "CONNECTED" : "UNREACHABLE");
        status.put("serverInfo", getServletContext().getServerInfo());
        status.put("hostname", InetAddress.getLocalHost().getHostName());

        mapper.writeValue(resp.getWriter(), status);
    }
}
