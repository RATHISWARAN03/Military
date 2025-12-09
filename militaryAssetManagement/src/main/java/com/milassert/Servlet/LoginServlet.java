package com.milassert.Servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;
import com.google.gson.Gson;
import com.milassert.daoimpl.Userdaoimpl;
import com.milassert.model.User;
import org.mindrot.jbcrypt.BCrypt;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");

        BufferedReader reader = req.getReader();
        Gson gson = new Gson();
        Map<String, String> body = gson.fromJson(reader, Map.class);

        String username = body.get("username");
        String password = body.get("password");
        username = username.trim();

        System.out.println("Login attempt: " + username);

        Userdaoimpl dao = new Userdaoimpl();
        User user = dao.findByUsername(username);

        if (user == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"error\":\"Invalid username\"}");
            return;
        }

        System.out.println("User found: " + user.getUsername());
        System.out.println("Stored hash: " + user.getPasswordHash());

        boolean match = BCrypt.checkpw(password, user.getPasswordHash());

        System.out.println("Password match: " + match);

        if (!match) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("Wrong password");
            return;
        }

        HttpSession session = req.getSession();
        session.setAttribute("user", user);

        resp.getWriter().write("{\"status\":\"success\",\"user\":{\"username\":\"" +
            user.getUsername() + "\"}}");
    }
}
