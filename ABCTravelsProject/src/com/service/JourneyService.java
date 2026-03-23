package com.service;

import com.util.DBConnection;
import java.sql.*;
import java.util.Scanner;
import java.time.LocalDate;

public class JourneyService {

    Scanner sc = new Scanner(System.in);

    public void addRoute() {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("Route ID: ");
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("Source: ");
            String source = sc.nextLine();

            System.out.print("Destination: ");
            String dest = sc.nextLine();

            System.out.print("Date (YYYY-MM-DD): ");
            String date = sc.nextLine();

            System.out.print("Price: ");
            double price = sc.nextDouble();

            System.out.print("Seats: ");
            int seats = sc.nextInt();

            String q = "INSERT INTO routes VALUES (?,?,?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(q);

            ps.setInt(1, id);
            ps.setString(2, source);
            ps.setString(3, dest);
            ps.setDate(4, Date.valueOf(date));
            ps.setDouble(5, price);
            ps.setInt(6, seats);

            ps.executeUpdate();

            System.out.println("✅ Route Added");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewRoutes() {
        try {
            Connection con = DBConnection.getConnection();

            ResultSet rs = con.prepareStatement("SELECT * FROM routes").executeQuery();

            while (rs.next()) {
                System.out.println(
                        rs.getInt("route_id") + " | " +
                        rs.getString("source") + " -> " +
                        rs.getString("destination") + " | " +
                        rs.getDate("journey_date") + " | ₹" +
                        rs.getDouble("ticket_price") + " | Seats: " +
                        rs.getInt("seats_available")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void bookTicket() {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("Source: ");
            String source = sc.nextLine();

            System.out.print("Destination: ");
            String dest = sc.nextLine();

            System.out.print("Date: ");
            String date = sc.nextLine();

            System.out.print("Passengers: ");
            int p = sc.nextInt();
            sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM routes WHERE source=? AND destination=?");
            ps.setString(1, source);
            ps.setString(2, dest);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                double base = rs.getDouble("ticket_price");
                double total = base * p;

                LocalDate d = LocalDate.parse(date);

                if (d.getDayOfWeek().toString().equals("SATURDAY") ||
                    d.getDayOfWeek().toString().equals("SUNDAY")) {
                    total += 200;
                }

                total += total * 0.18;

                PreparedStatement order = con.prepareStatement(
                        "INSERT INTO orders(route_id,journey_date,passengers,amount,status) VALUES (?,?,?,?,?)");

                order.setInt(1, rs.getInt("route_id"));
                order.setDate(2, Date.valueOf(date));
                order.setInt(3, p);
                order.setDouble(4, total);
                order.setString(5, "BOOKED");

                order.executeUpdate();

                System.out.println("✅ Booking Done");
                System.out.println("💰 Total Bill: ₹" + total);

            } else {
                System.out.println("❌ Route not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}