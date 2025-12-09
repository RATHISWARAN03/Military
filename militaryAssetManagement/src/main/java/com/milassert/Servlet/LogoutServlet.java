package com.milassert.Servlet;

import java.io.IOException;

import com.milassert.model.User;
import com.milassert.util.TransactionDetails;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/api/auth/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session != null) {
            User u = (User) session.getAttribute("user");
            if (u != null) {
                TransactionDetails.log(u.getId(), "LOGOUT", "User logged out");
            }
            session.invalidate();
        }
        resp.setStatus(HttpServletResponse.SC_OK);
    }
}
