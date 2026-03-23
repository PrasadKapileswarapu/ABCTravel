package com.service;

import com.util.DBConnection;
import java.sql.*;
import java.util.Scanner;

public class UserService {

    Scanner sc = new Scanner(System.in);

    public void registerUser() {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("First Name: ");
            String firstName = sc.nextLine();

            System.out.print("Last Name: ");
            String lastName = sc.nextLine();

            System.out.print("Mobile: ");
            String mobile = sc.nextLine();

            System.out.print("Gender: ");
            String gender = sc.nextLine();

            System.out.print("Email: ");
            String email = sc.nextLine();

            System.out.print("Password: ");
            String password = sc.nextLine();

            String query = "INSERT INTO users(first_name,last_name,mobile_number,gender,email,password,failed_count,account_status) VALUES (?,?,?,?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, firstName);
            ps.setString(2, lastName);
            ps.setString(3, mobile);
            ps.setString(4, gender);
            ps.setString(5, email);
            ps.setString(6, password);
            ps.setInt(7, 0);
            ps.setString(8, "ACTIVE");

            ps.executeUpdate();
            System.out.println("✅ Registered Successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean loginUser() {
        try {
            Connection con = DBConnection.getConnection();

            System.out.print("Email: ");
            String email = sc.nextLine();

            System.out.print("Password: ");
            String password = sc.nextLine();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM users WHERE email=?");
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String dbPass = rs.getString("password");
                int count = rs.getInt("failed_count");
                String status = rs.getString("account_status");

                if (status.equals("LOCKED")) {
                    System.out.println("🚫 Account LOCKED");
                    return false;
                }

                if (dbPass.equals(password)) {

                    PreparedStatement reset = con.prepareStatement(
                            "UPDATE users SET failed_count=0 WHERE email=?");
                    reset.setString(1, email);
                    reset.executeUpdate();

                    System.out.println("✅ Login Successful");
                    return true;

                } else {

                    count++;

                    String newStatus = count >= 5 ? "LOCKED" : "ACTIVE";

                    PreparedStatement update = con.prepareStatement(
                            "UPDATE users SET failed_count=?, account_status=? WHERE email=?");

                    update.setInt(1, count);
                    update.setString(2, newStatus);
                    update.setString(3, email);

                    update.executeUpdate();

                    System.out.println("❌ Wrong Password (" + count + ")");

                    if (newStatus.equals("LOCKED")) {
                        System.out.println("🚫 Account LOCKED");
                    }

                    return false;
                }

            } else {
                System.out.println("❌ User not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}