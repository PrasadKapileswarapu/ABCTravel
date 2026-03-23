package com;

import com.service.UserService;
import com.service.JourneyService;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        UserService userService = new UserService();
        JourneyService journeyService = new JourneyService();

        boolean login = false;
        
        System.out.println("===ABC TRAVELS AGENCY===");
        while (true) {

            System.out.println("\n1.Register\n2.Login\n3.Add Route\n4.View Routes\n5.Book Ticket\n6.Exit");

            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {

                case 1:
                    userService.registerUser();
                    break;

                case 2:
                    login = userService.loginUser();
                    break;

                case 3:
                    if (login) journeyService.addRoute();
                    else System.out.println("Login first");
                    break;

                case 4:
                    if (login) journeyService.viewRoutes();
                    else System.out.println("Login first");
                    break;

                case 5:
                    if (login) journeyService.bookTicket();
                    else System.out.println("Login first");
                    break;

                case 6:
                    System.exit(0);

                default:
                    System.out.println("Invalid");
            }
        }
    }
}