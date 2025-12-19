package com.ticket;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SearchTicketServlet")
public class SearchTicketServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;  // ✅ FIX

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String from = req.getParameter("from");
        String to = req.getParameter("to");
        String date = req.getParameter("date");

        res.setContentType("text/html");
        res.getWriter().println(
            "<h2>Searching tickets from " + from +
            " to " + to +
            " on " + date + "</h2>"
        );
    }
}
