package org.university;

import org.university.config.DBConnection;

public class Main {
    public static void main(String[] args) {
        try {
            DBConnection.getConnection();
            System.out.println("DB Connected Successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}