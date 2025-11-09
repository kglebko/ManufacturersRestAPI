package com.example.servlet;

import com.example.Manufacturer;
import com.example.ManufacturerDAO;
import com.example.User;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "ManufacturerServlet", urlPatterns = {"/api/manufacturers/*"})
public class ManufacturerServlet extends HttpServlet {

    private ManufacturerDAO dao;
    private Gson gson = new Gson();

    @Override
    public void init() throws ServletException {
        dao = new ManufacturerDAO();
    }

    private boolean checkAuth(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
            resp.getWriter().write("{\"message\":\"Authentication required\"}");
            return false;
        }
        return true;
    }

    /**
     * GET /api/manufacturers → findAll()
     * GET /api/manufacturers/{id} → findEntityById(id)
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json; charset=UTF-8");
        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // /api/manufacturers
                List<Manufacturer> all = dao.getAll();
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(gson.toJson(all));
            } else {
                // /api/manufacturers/{id}
                Long id = Long.parseLong(pathInfo.substring(1));
                Optional<Manufacturer> m = dao.getById(id);
                if (m.isPresent()) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    resp.getWriter().write(gson.toJson(m.get()));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"message\":\"Manufacturer not found\"}");
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"message\":\"Invalid id format\"}");
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"message\":\"Database error\"}");
        }
    }

    /**
     * POST /api/manufacturers → create(manufacturer)
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!checkAuth(req, resp)) return;

        resp.setContentType("application/json; charset=UTF-8");

        try (BufferedReader reader = req.getReader()) {
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            if (json == null || !json.has("name") || !json.has("country")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"message\":\"name and country required\"}");
                return;
            }

            String name = json.get("name").getAsString();
            String country = json.get("country").getAsString();

            Manufacturer m = new Manufacturer(name, country);
            Long newId = dao.create(m);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(gson.toJson(m));
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"message\":\"Database error\"}");
        }
    }

    /**
     * PUT /api/manufacturers/{id} → update(manufacturer)
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!checkAuth(req, resp)) return;

        resp.setContentType("application/json; charset=UTF-8");
        String pathInfo = req.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"message\":\"id required in path\"}");
            return;
        }

        try {
            Long id = Long.parseLong(pathInfo.substring(1));

            try (BufferedReader reader = req.getReader()) {
                JsonObject json = gson.fromJson(reader, JsonObject.class);
                if (json == null || !json.has("name") || !json.has("country")) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"message\":\"name and country required\"}");
                    return;
                }

                String name = json.get("name").getAsString();
                String country = json.get("country").getAsString();

                Manufacturer m = new Manufacturer(id, name, country);
                boolean updated = dao.update(m);

                if (updated) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    resp.getWriter().write(gson.toJson(m));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"message\":\"Manufacturer not found\"}");
                }
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"message\":\"Invalid id format\"}");
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"message\":\"Database error\"}");
        }
    }

    /**
     * DELETE /api/manufacturers/{id} → delete(id)
     * DELETE /api/manufacturers?name="..." → delete(manufacturer)
     */
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!checkAuth(req, resp)) return;

        resp.setContentType("application/json; charset=UTF-8");
        String pathInfo = req.getPathInfo();
        String nameParam = req.getParameter("name");

        try {
            boolean deleted = false;

            if (pathInfo != null && !pathInfo.equals("/")) {
                // DELETE by ID
                Long id = Long.parseLong(pathInfo.substring(1));
                deleted = dao.delete(id);
            } else if (nameParam != null && !nameParam.isBlank()) {
                // DELETE by name
                Optional<Manufacturer> m = dao.getByName(nameParam);
                if (m.isPresent()) {
                    deleted = dao.delete(m.get().getId());
                }
            }

            if (deleted) {
                resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
                resp.getWriter().write("{\"message\":\"Производитель удалён успешно\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"message\":\"Производитель не найден\"}");
            }

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"message\":\"Invalid id format\"}");
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"message\":\"Database error\"}");
        }
    }
}
