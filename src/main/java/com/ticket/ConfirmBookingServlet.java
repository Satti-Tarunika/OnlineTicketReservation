package com.ticket;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ConfirmBookingServlet")
public class ConfirmBookingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String ticketId = req.getParameter("ticketId");
        String passengerName = req.getParameter("passengerName");
        String phone = req.getParameter("phone");

        res.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");

        PrintWriter out = res.getWriter();

        Connection con = null;

        try {

            con = DBConnection.getConnection();

            con.setAutoCommit(false);

            // 1. Get ticket details and lock the row
            String checkSql =
                    "SELECT * FROM tickets WHERE ticket_id = ? FOR UPDATE";

            PreparedStatement checkPs =
                    con.prepareStatement(checkSql);

            checkPs.setInt(1, Integer.parseInt(ticketId));

            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) {

                out.println("<h2>Booking Failed</h2>");
                out.println("<p>Ticket not found.</p>");

                rs.close();
                checkPs.close();
                con.rollback();
                return;
            }

            String busName = rs.getString("bus_name");
            String source = rs.getString("source");
            String destination = rs.getString("destination");
            String travelDate = rs.getDate("travel_date").toString();
            String departure = rs.getTime("departure_time").toString();
            String arrival = rs.getTime("arrival_time").toString();
            double fare = rs.getDouble("fare");
            int seats = rs.getInt("available_seats");

            rs.close();
            checkPs.close();

            // 2. Check seats
            if (seats <= 0) {

                out.println("<h2>Booking Failed</h2>");
                out.println("<p>No seats available.</p>");

                con.rollback();
                return;
            }

            // 3. Insert booking
            String bookingSql =
                    "INSERT INTO bookings "
                    + "(ticket_id, passenger_name, phone) "
                    + "VALUES (?, ?, ?)";

            PreparedStatement bookingPs =
                    con.prepareStatement(
                            bookingSql,
                            java.sql.Statement.RETURN_GENERATED_KEYS
                    );

            bookingPs.setInt(1, Integer.parseInt(ticketId));
            bookingPs.setString(2, passengerName);
            bookingPs.setString(3, phone);

            bookingPs.executeUpdate();

            ResultSet generatedKeys =
                    bookingPs.getGeneratedKeys();

            int bookingId = 0;

            if (generatedKeys.next()) {
                bookingId = generatedKeys.getInt(1);
            }

            generatedKeys.close();
            bookingPs.close();

            // 4. Reduce available seats
            String seatSql =
                    "UPDATE tickets "
                    + "SET available_seats = available_seats - 1 "
                    + "WHERE ticket_id = ?";

            PreparedStatement seatPs =
                    con.prepareStatement(seatSql);

            seatPs.setInt(1, Integer.parseInt(ticketId));

            seatPs.executeUpdate();

            seatPs.close();

            // 5. Save everything
            con.commit();

            // =========================
            // TICKET PAGE
            // =========================

            out.println("<html>");
            out.println("<head>");

            out.println("<meta charset='UTF-8'>");

            out.println("<title>Ticket Confirmation</title>");

            out.println("<style>");

            out.println("body {");
            out.println("font-family: Arial;");
            out.println("background:#f2f2f2;");
            out.println("padding:30px;");
            out.println("}");

            out.println(".ticket {");
            out.println("width:550px;");
            out.println("margin:auto;");
            out.println("background:white;");
            out.println("padding:30px;");
            out.println("border-radius:12px;");
            out.println("box-shadow:0 0 12px #aaa;");
            out.println("}");

            out.println("h2 {");
            out.println("text-align:center;");
            out.println("}");

            out.println(".success {");
            out.println("text-align:center;");
            out.println("font-size:18px;");
            out.println("}");

            out.println(".line {");
            out.println("border-top:1px dashed #999;");
            out.println("margin:20px 0;");
            out.println("}");

            out.println(".row {");
            out.println("margin:12px 0;");
            out.println("}");

            out.println(".label {");
            out.println("font-weight:bold;");
            out.println("}");

            out.println(".route {");
            out.println("font-size:20px;");
            out.println("font-weight:bold;");
            out.println("text-align:center;");
            out.println("}");

            out.println(".button {");
            out.println("display:block;");
            out.println("text-align:center;");
            out.println("margin-top:25px;");
            out.println("}");

            out.println("</style>");

            out.println("</head>");

            out.println("<body>");

            out.println("<div class='ticket'>");

            out.println("<h2>🎫 Ticket Booking Successful</h2>");

            out.println("<p class='success'>Your ticket has been confirmed!</p>");

            out.println("<div class='line'></div>");

            out.println("<div class='row'>");
            out.println("<span class='label'>Booking ID:</span> "
                    + bookingId);
            out.println("</div>");

            out.println("<div class='row'>");
            out.println("<span class='label'>Passenger Name:</span> "
                    + passengerName);
            out.println("</div>");

            out.println("<div class='row'>");
            out.println("<span class='label'>Phone:</span> "
                    + phone);
            out.println("</div>");

            out.println("<div class='line'></div>");

            out.println("<div class='route'>");
            out.println(source + " → " + destination);
            out.println("</div>");

            out.println("<div class='row'>");
            out.println("<span class='label'>Bus:</span> "
                    + busName);
            out.println("</div>");

            out.println("<div class='row'>");
            out.println("<span class='label'>Date:</span> "
                    + travelDate);
            out.println("</div>");

            out.println("<div class='row'>");
            out.println("<span class='label'>Departure:</span> "
                    + departure);
            out.println("</div>");

            out.println("<div class='row'>");
            out.println("<span class='label'>Arrival:</span> "
                    + arrival);
            out.println("</div>");

            out.println("<div class='row'>");
            out.println("<span class='label'>Fare:</span> ₹"
                    + fare);
            out.println("</div>");

            out.println("<div class='row'>");
            out.println("<span class='label'>Status:</span> Confirmed");
            out.println("</div>");

            out.println("<div class='line'></div>");

            out.println("<p class='success'>Thank you for booking with us!</p>");

            out.println("<div class='button'>");
            out.println("<a href='index.html'>Book Another Ticket</a>");
            out.println("</div>");

            out.println("</div>");

            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {

            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            out.println("<h2>Booking Failed</h2>");

            out.println("<pre>");
            e.printStackTrace(out);
            out.println("</pre>");

        } finally {

            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}