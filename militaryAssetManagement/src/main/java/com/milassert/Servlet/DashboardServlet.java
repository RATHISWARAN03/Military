package com.milassert.Servlet;

import java.io.IOException;
import java.time.LocalDate;
import com.google.gson.Gson;
import com.milassert.daoimpl.Dashboarddaoimpl;
import com.milassert.model.Dashboard;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/dashboard/summary")
public class DashboardServlet extends HttpServlet {

    private final Dashboarddaoimpl dashboarddaoimpl = new Dashboarddaoimpl();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        Integer baseId = parseInt(req.getParameter("baseId"));
        Integer assetTypeId = parseInt(req.getParameter("assetTypeId"));
        LocalDate from = parseDate(req.getParameter("from"));
        LocalDate to = parseDate(req.getParameter("to"));

        Dashboard summary = dashboarddaoimpl.computeSummary(baseId, assetTypeId, from, to);
        resp.getWriter().write(gson.toJson(summary));
    }

    private Integer parseInt(String s) {
        try { return (s == null || s.isBlank()) ? null : Integer.parseInt(s); }
        catch (Exception e) { return null; }
    }

    private LocalDate parseDate(String s) {
        try { return (s == null || s.isBlank()) ? null : LocalDate.parse(s); }
        catch (Exception e) { return null; }
    }
}
