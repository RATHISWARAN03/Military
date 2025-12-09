package com.milassert.Servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.milassert.daoimpl.Assignmentdaoimpl;
import com.milassert.model.Assignment;
import com.milassert.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/assignments")
public class AssignmentServlet extends HttpServlet {

    private final Assignmentdaoimpl assignmentdaoimpl = new Assignmentdaoimpl();
    private final Gson gson = new GsonBuilder()
    	    .registerTypeAdapter(LocalDate.class,
    	        (JsonSerializer<LocalDate>) (date, type, json) -> new JsonPrimitive(date.toString()))
    	    .create();


    static class AssignmentRequest {
        Integer baseId;
        String personnel;
        Integer assetTypeId;
        Integer quantity;
        String issueDate;
        String status;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("user");

        BufferedReader reader = req.getReader();
        AssignmentRequest body = gson.fromJson(reader, AssignmentRequest.class);

        Assignment a = new Assignment();
        a.setBaseId(body.baseId != null ? body.baseId : user.getBaseId());
        a.setPersonnelName(body.personnel);
        a.setAssetTypeId(body.assetTypeId);
        a.setQuantity(body.quantity);
        a.setIssueDate(
        	    body.issueDate != null
        	        ? LocalDate.parse(body.issueDate)
        	        : LocalDate.now()
        	);

        a.setStatus(body.status != null ? body.status : "ASSIGNED");

        assignmentdaoimpl.save(a, user.getId());
        resp.getWriter().write("{\"message\":\"Assignment saved\"}");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");

        Integer baseId = parseInt(req.getParameter("baseId"));
        Integer assetTypeId = parseInt(req.getParameter("assetTypeId"));
        LocalDate from = parseDate(req.getParameter("from"));
        LocalDate to = parseDate(req.getParameter("to"));
        String status = req.getParameter("status");

        List<Assignment> list = assignmentdaoimpl.findByFilters(baseId, assetTypeId, from, to, status);
        resp.getWriter().write(gson.toJson(list));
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
