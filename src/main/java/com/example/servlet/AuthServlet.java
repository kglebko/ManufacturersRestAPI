package com.example.servlet;

import com.example.User;
import com.example.UserDAO;
import com.example.PasswordUtil;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet(name = "AuthServlet", urlPatterns = {"/auth/*"})
public class AuthServlet extends HttpServlet {

    private UserDAO userDAO;
    private Gson gson = new Gson();

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        String path = req.getPathInfo();

        try (BufferedReader reader = req.getReader()) {
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            if (json == null || !json.has("login") || !json.has("password")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"message\":\"login and password required\"}");
                return;
            }

            String login = json.get("login").getAsString();
            String password = json.get("password").getAsString();
            String fullName = json.has("fullName") ? json.get("fullName").getAsString() : null;

            if ("/register".equalsIgnoreCase(path)) {
                Optional<User> existing = userDAO.findByLogin(login);
                if (existing.isPresent()) {
                    resp.setStatus(HttpServletResponse.SC_CONFLICT);
                    resp.getWriter().write("{\"message\":\"Пользователь уже существует\"}");
                    return;
                }
                String hash = PasswordUtil.sha256(password);
                User user = new User(login, hash, "user", fullName);
                Long id = userDAO.create(user);
                user.setId(id);
                resp.setStatus(HttpServletResponse.SC_CREATED);
                resp.getWriter().write(gson.toJson(user));
                return;
            } else if ("/login".equalsIgnoreCase(path)) {
                Optional<User> found = userDAO.findByLogin(login);
                if (found.isEmpty()) {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    resp.getWriter().write("{\"message\":\"Invalid credentials\"}");
                    return;
                }
                User user = found.get();
                String hash = PasswordUtil.sha256(password);
                if (!user.getPasswordHash().equals(hash)) {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    resp.getWriter().write("{\"message\":\"Invalid credentials\"}");
                    return;
                }

                HttpSession oldSession = req.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate();
                }

                HttpSession newSession = req.getSession(true);
                User safeUser = new User(user.getId(), user.getLogin(), null, user.getRole(), user.getFullName());
                newSession.setAttribute("user", safeUser);
                newSession.setAttribute("counter", 1); // начинаем счетчик с 1

                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write("{\"message\":\"Login successful\", \"session\":\"" + newSession.getId() + "\"}");
                return;
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"message\":\"Unknown auth action\"}");
            }
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"message\":\"DB error\"}");
            e.printStackTrace();
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().write("{\"message\":\"Logged out successfully\"}");
    }
}