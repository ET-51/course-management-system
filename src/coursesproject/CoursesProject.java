package coursesproject;

import java.sql.*;
import java.util.*;

public class CoursesProject {

   
    // Configure a local Oracle database via environment variables.
    // Never commit usernames or passwords to source control.
    private static final String URL_ENV = "COURSE_DB_URL";
    private static final String USER_ENV = "COURSE_DB_USER";
    private static final String PASSWORD_ENV = "COURSE_DB_PASSWORD";

    private static String requiredEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing environment variable: " + key);
        }
        return value;
    }

    public static void main(String[] args) {
        String url;
        String user;
        String password;
        try {
            url = requiredEnv(URL_ENV);
            user = requiredEnv(USER_ENV);
            password = requiredEnv(PASSWORD_ENV);
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.err.println("See README.md for database setup and configuration.");
            return;
        }

        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Oracle JDBC driver was not found on the classpath.");
            System.err.println("Download an Oracle JDBC driver and follow README.md.");
            return;
        }

        try (Connection con = DriverManager.getConnection(url, user, password);
             Scanner sc = new Scanner(System.in)) {

            System.out.println("Connected to Oracle.\n");

            boolean running = true;
            while (running) {
                printMenu();
                System.out.print("Enter your choice> ");
                int choice = readInt(sc);

                try {
                    switch (choice) {
                        case 0:
                            System.out.println("TERMINATING PROGRAM....");
                            running = false;
                            break;
                        case 1:
                            viewAllCourses(con);
                            break;
                        case 2:
                            insertCourse(con, sc);
                            break;
                        case 3:
                            deleteCourse(con, sc);
                            break;
                        case 4:
                            updateCourse(con, sc);
                            break;
                        case 5:
                            viewSpecificCourse(con, sc);
                            break;
                        default:
                            System.out.println("Invalid choice. Please try again.");
                    }
                } catch (SQLException e) {
                    // A failed operation (e.g., duplicate code) should not end the menu.
                    System.err.println("Database operation failed: " + e.getMessage());
                }
                System.out.println();
            }

        } catch (SQLException e) {
            System.err.println("Could not connect to the Oracle database: " + e.getMessage());
            System.err.println("Check that Oracle is running, the JDBC URL is correct, and the account has access.");
        }
    }

    private static void printMenu() {
        System.out.println("Enter 0 to terminate>");
        System.out.println("Enter 1 to view the table>");
        System.out.println("Enter 2 to insert>");
        System.out.println("Enter 3 to delete>");
        System.out.println("Enter 4 to update>");
        System.out.println("Enter 5 to view a specific course>");
    }

    private static int readInt(Scanner sc) {
        while (true) {
            String line = sc.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException ex) {
                System.out.print("Please enter a number: ");
            }
        }
    }


    private static void viewAllCourses(Connection con) throws SQLException {
        String sql = "SELECT Code, Title, Semester, Year, Grade FROM Courses ORDER BY Code";
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.printf("%-10s %-30s %-10s %-6s %-6s%n",
                    "Code", "Title", "Semester", "Year", "Grade");
            System.out.println("==============================================================");

            boolean any = false;
            while (rs.next()) {
                any = true;
                String code = rs.getString("Code");
                String title = rs.getString("Title");
                String semester = rs.getString("Semester");
                int year = rs.getInt("Year");
                String grade = rs.getString("Grade");

                System.out.printf("%-10s %-30s %-10s %-6d %-6s%n",
                        code, title, semester, year, grade);
            }

            if (!any) {
                System.out.println("No courses found.");
            }
        }
    }

  
    private static void insertCourse(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter the code: ");
        String code = sc.nextLine().trim();

        System.out.print("Enter the title: ");
        String title = sc.nextLine().trim();

        System.out.print("Enter the semester: ");
        String semester = sc.nextLine().trim();

        int year;
        while (true) {
            System.out.print("Enter the year: ");
            String yearStr = sc.nextLine().trim();
            try {
                year = Integer.parseInt(yearStr);
                break;
            } catch (NumberFormatException ex) {
                System.out.println("Invalid year. Please enter a number.");
            }
        }

        System.out.print("Enter the grade: ");
        String grade = sc.nextLine().trim();

        String sql = "INSERT INTO Courses (Code, Title, Semester, Year, Grade) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, title);
            ps.setString(3, semester);
            ps.setInt(4, year);
            ps.setString(5, grade);

            int rows = ps.executeUpdate();
            System.out.println(rows + " course(s) inserted.");
        }
    }

 
    private static boolean courseExists(Connection con, String code) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Courses WHERE Code = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
        }
    }

  
    private static void deleteCourse(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter the code of the course you want to delete: ");
        String code = sc.nextLine().trim();

        if (!courseExists(con, code)) {
            System.out.println("Invalid course code. Please try again.");
            return;
        }

        String sql = "DELETE FROM Courses WHERE Code = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            int rows = ps.executeUpdate();
            System.out.println(rows + " course(s) deleted.");
        }
    }


    private static void updateCourse(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter the code of the course you want to update: ");
        String code = sc.nextLine().trim();

        if (!courseExists(con, code)) {
            System.out.println("Invalid course code. Please try again.");
            return;
        }

        System.out.print("Enter the new title or press enter if you do not want to update it> ");
        String newTitle = sc.nextLine();

        System.out.print("Enter the new semester or press enter if you do not want to update it> ");
        String newSemester = sc.nextLine();

        System.out.print("Enter the new year or press enter if you do not want to update it> ");
        String newYearStr = sc.nextLine();

        System.out.print("Enter the new grade or press enter if you do not want to update it> ");
        String newGrade = sc.nextLine();

        StringBuilder sql = new StringBuilder("UPDATE Courses SET ");
        List<Object> params = new ArrayList<>();

        if (!newTitle.trim().isEmpty()) {
            sql.append("Title = ?");
            params.add(newTitle.trim());
        }
        if (!newSemester.trim().isEmpty()) {
            if (!params.isEmpty()) sql.append(", ");
            sql.append("Semester = ?");
            params.add(newSemester.trim());
        }
        if (!newYearStr.trim().isEmpty()) {
            if (!params.isEmpty()) sql.append(", ");
            sql.append("Year = ?");
            try {
                params.add(Integer.parseInt(newYearStr.trim()));
            } catch (NumberFormatException ex) {
                System.out.println("Invalid year. Update cancelled.");
                return;
            }
        }
        if (!newGrade.trim().isEmpty()) {
            if (!params.isEmpty()) sql.append(", ");
            sql.append("Grade = ?");
            params.add(newGrade.trim());
        }

        if (params.isEmpty()) {
            System.out.println("No fields to update.");
            return;
        }

        sql.append(" WHERE Code = ?");
        params.add(code);

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object val = params.get(i);
                if (val instanceof Integer) {
                    ps.setInt(i + 1, (Integer) val);
                } else {
                    ps.setString(i + 1, val.toString());
                }
            }
            int rows = ps.executeUpdate();
            System.out.println(rows + " course(s) updated.");
        }
    }

   
    private static void viewSpecificCourse(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter the code of the course you want to view: ");
        String code = sc.nextLine().trim();

        if (!courseExists(con, code)) {
            System.out.println("Invalid course code. Please try again.");
            return;
        }

        String sql = "SELECT Code, Title, Semester, Year, Grade FROM Courses WHERE Code = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.printf("%-10s %-30s %-10s %-6s %-6s%n",
                        "Code", "Title", "Semester", "Year", "Grade");
                System.out.println("==============================================================");

                if (rs.next()) {
                    System.out.printf("%-10s %-30s %-10s %-6d %-6s%n",
                            rs.getString("Code"),
                            rs.getString("Title"),
                            rs.getString("Semester"),
                            rs.getInt("Year"),
                            rs.getString("Grade"));
                }
            }
        }
    }
}
