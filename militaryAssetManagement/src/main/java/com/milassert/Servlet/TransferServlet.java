package com.milassert.Servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.milassert.daoimpl.Transferdaoimpl;
import com.milassert.model.Transfer;
import com.milassert.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/transfers")
public class TransferServlet extends HttpServlet {

    private final Transferdaoimpl transferdaoimpl = new Transferdaoimpl();
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (date, type, json) -> new JsonPrimitive(date.toString()))
            .create();

    static class TransferRequest {
        Integer fromBaseId;
        Integer toBaseId;
        Integer assetTypeId;
        Integer quantity;
        String date;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("user");

        BufferedReader reader = req.getReader();
        TransferRequest body = gson.fromJson(reader, TransferRequest.class);
        if (body.fromBaseId == null || body.toBaseId == null ||
            body.assetTypeId == null || body.quantity == null || body.date == null) {

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"message\":\"Missing required fields\"}");
            return;
        }
        
        if (body.fromBaseId.intValue() == body.toBaseId.intValue()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"message\":\"From and To base cannot be same\"}");
            return;
        }

        Transfer t = new Transfer();
        t.setFromBaseId(body.fromBaseId);
        t.setToBaseId(body.toBaseId);
        t.setAssetTypeId(body.assetTypeId);
        t.setQuantity(body.quantity);
        t.setTransferDate(LocalDate.parse(body.date));

        transferdaoimpl.save(t, user.getId());

        resp.getWriter().write("{\"message\":\"Transfer saved\"}");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");

        Integer baseId = parseInt(req.getParameter("baseId"));
        Integer assetTypeId = parseInt(req.getParameter("assetTypeId"));
        LocalDate from = parseDate(req.getParameter("from"));
        LocalDate to = parseDate(req.getParameter("to"));

        List<Transfer> list = transferdaoimpl.findByFilters(baseId, assetTypeId, from, to);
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
