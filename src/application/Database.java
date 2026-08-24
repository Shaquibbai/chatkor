package application;

import java.sql.*;
import java.util.ArrayList;

public class Database {

    // Change these if your MySQL setup is different
    private static final String URL =
            "jdbc:mysql://localhost:3306/chat_kor";

    private static final String USER = "root";

    private static final String PASSWORD = "shaquib";

    // -----------------------------
    // Connect to MySQL
    // -----------------------------
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(URL, USER, PASSWORD);

    }

    // -----------------------------
    // Register New User
    // -----------------------------
    public static boolean registerUser(String username, String password) {

        String sql =
                "INSERT INTO users(username,password) VALUES(?,?)";

        try (
                Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, username);
            ps.setString(2, password);

            ps.executeUpdate();

            return true;

        } catch (SQLException e) {

            System.out.println(e.getMessage());

            return false;

        }

    }

    // -----------------------------
    // Login User
    // -----------------------------
    public static boolean loginUser(String username, String password) {

        String sql =
                "SELECT * FROM users WHERE username=? AND password=?";

        try (
                Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {

            e.printStackTrace();

            return false;

        }

    }

    // -----------------------------
    // Get All Users
    // -----------------------------
    public static ArrayList<String> getAllUsers() {

        ArrayList<String> users = new ArrayList<>();

        String sql =
                "SELECT username FROM users ORDER BY username";

        try (
                Connection con = getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)
        ) {

            while (rs.next()) {

                users.add(rs.getString("username"));

            }

        } catch (SQLException e) {

            e.printStackTrace();

        }

        return users;

    }

    // -----------------------------
    // Save Message
    // -----------------------------
    public static void saveMessage(

            String sender,

            String receiver,

            String message,

            String imagePath){

        String sql =

                "INSERT INTO messages"

                +"(sender,receiver,message,image_path)"

                +" VALUES(?,?,?,?)";

        try(

                Connection con = getConnection();

                PreparedStatement ps =
                        con.prepareStatement(sql)

        ){

            ps.setString(1,sender);

            ps.setString(2,receiver);

            ps.setString(3,message);

            ps.setString(4,imagePath);

            ps.executeUpdate();

        }

        catch(Exception e){

            e.printStackTrace();

        }

    }

    // -----------------------------
    // Load Conversation
    // -----------------------------
    public static ArrayList<String> loadConversation(String user1,
                                                     String user2) {

        ArrayList<String> messages = new ArrayList<>();

        String sql =

                "SELECT * FROM messages " +
                "WHERE (sender=? AND receiver=?) " +
                "OR (sender=? AND receiver=?) " +
                "ORDER BY time";

        try (

                Connection con = getConnection();

                PreparedStatement ps = con.prepareStatement(sql)

        ) {

            ps.setString(1, user1);

            ps.setString(2, user2);

            ps.setString(3, user2);

            ps.setString(4, user1);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

            	if(rs.getString("image_path") != null){

            	    messages.add(
            	        "IMAGE|"
            	        + rs.getString("sender")
            	        + "|"
            	        + rs.getString("image_path")
            	    );

            	}
            	else{

            	    messages.add(
            	        rs.getString("sender")
            	        + ": "
            	        + rs.getString("message")
            	    );

            	}

            }
        }

        catch (SQLException e) {

            e.printStackTrace();

        }

        return messages;

        }
    
    
} 


