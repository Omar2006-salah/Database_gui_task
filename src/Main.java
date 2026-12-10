import java.sql.*;
public class Main {

    public static void main(String[] args)  {
        try (Connection con = DbConnection.get()) {
            System.out.println("good connection");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
