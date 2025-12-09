package com.milassert.Servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.milassert.daoimpl.Purchasedaoimpl;
import com.milassert.model.Purchase;
import com.milassert.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/purchases")
public class PurchaseServlet extends HttpServlet {

    private final Purchasedaoimpl purchasedaoimpl = new Purchasedaoimpl();
    private final Gson gson = new GsonBuilder()
    	    .registerTypeAdapter(LocalDate.class,
    	        (JsonSerializer<LocalDate>) (date, type, json) -> new JsonPrimitive(date.toString()))
    	    .create();


    static class PurchaseRequest {
        Integer baseId;
        Integer assetTypeId;   // FIXED → match frontend
        Integer quantity;
        String date;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {   // FIXED
            resp.setStatus(401);
            resp.getWriter().write("{\"error\":\"Not logged in\"}");
            return;
        }

        User user = (User) session.getAttribute("user");

        BufferedReader reader = req.getReader();
        PurchaseRequest body = gson.fromJson(reader, PurchaseRequest.class);

        Purchase p = new Purchase();
        p.setBaseId(body.baseId != null ? body.baseId : user.getBaseId());
        p.setAssetTypeId(body.assetTypeId);     // FIXED
        p.setQuantity(body.quantity);
        p.setPurchaseDate(LocalDate.parse(body.date));

        purchasedaoimpl.save(p, user.getId());

        resp.getWriter().write("{\"message\":\"Purchase saved\"}");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");

        Integer baseId = parseInt(req.getParameter("baseId"));
        Integer assetTypeId = parseInt(req.getParameter("assetTypeId"));
        LocalDate from = parseDate(req.getParameter("from"));
        LocalDate to = parseDate(req.getParameter("to"));

        List<Purchase> list = purchasedaoimpl.findByFilters(baseId, assetTypeId, from, to);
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
