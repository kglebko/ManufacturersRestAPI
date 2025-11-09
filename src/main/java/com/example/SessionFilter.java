package com.example;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

@WebFilter("/*")
public class SessionFilter implements Filter {

    private String logDir;

    @Override
    public void init(FilterConfig filterConfig) {
        // Получаем путь к webapp
        ServletContext context = filterConfig.getServletContext();
        logDir = context.getRealPath("/logs");
        if (logDir == null) {
            logDir = "logs"; // fallback
        }
        File dir = new File(logDir);
        if (!dir.exists()) dir.mkdirs();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (!(request instanceof HttpServletRequest) || !(response instanceof HttpServletResponse)) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(true);
        User sessionUser = (User) session.getAttribute("user");

        // Счётчик запросов
        Integer counter = (Integer) session.getAttribute("counter");
        if (counter == null) counter = 0;
        counter++;
        session.setAttribute("counter", counter);

        // Логгер
        Logger logger = (Logger) session.getAttribute("logger");
        if (logger == null) {
            logger = Logger.getLogger("session-" + session.getId());
            logger.setUseParentHandlers(false);
            try {
                FileHandler fh = new FileHandler(logDir + "/session-" + session.getId() + ".log", true);
                fh.setFormatter(new SimpleFormatter());
                logger.addHandler(fh);
            } catch (IOException e) {
                e.printStackTrace();
            }
            session.setAttribute("logger", logger);
        }

        String userInfo = (sessionUser == null) ? "anonymous" : sessionUser.getLogin() + "(" + sessionUser.getRole() + ")";
        logger.info("Request #" + counter + " [" + userInfo + "] " + req.getMethod() + " " + req.getRequestURI());

        // Для отладки
        resp.setHeader("X-Session-Id", session.getId());
        resp.setHeader("X-Session-Counter", String.valueOf(counter));

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() { }
}
