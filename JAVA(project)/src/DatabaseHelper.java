import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

// This class handles all SQLite database work using JDBC.
public class DatabaseHelper {
    // Database file name (saved in the project folder)
    private static final String DB_URL = "jdbc:sqlite:inventory.db";

    // Step 1: Connect to the SQLite database
    public static Connection connect() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new SQLException("SQLite JDBC driver not found in lib/ folder.");
        }
        return DriverManager.getConnection(DB_URL);
    }

    // Step 2: Create the 'products' table if it does not exist yet
    public static void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS products ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "category TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "price REAL NOT NULL)";

        Connection conn = connect();
        Statement stmt = conn.createStatement();
        stmt.execute(sql);
        stmt.close();
        conn.close();
    }

    // INSERT: Save a new product into the database
    public static void addProduct(Product p) throws SQLException {
        String sql = "INSERT INTO products (name, category, quantity, price) VALUES (?, ?, ?, ?)";

        Connection conn = connect();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, p.getName());
        ps.setString(2, p.getCategory());
        ps.setInt(3, p.getQuantity());
        ps.setDouble(4, p.getPrice());
        ps.executeUpdate();

        ps.close();
        conn.close();
    }

    // READ: Get all products from the database
    public static ArrayList<Product> getAllProducts() throws SQLException {
        ArrayList<Product> list = new ArrayList<Product>();
        String sql = "SELECT id, name, category, quantity, price FROM products ORDER BY id";

        Connection conn = connect();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            int id = rs.getInt("id");
            String name = rs.getString("name");
            String category = rs.getString("category");
            int qty = rs.getInt("quantity");
            double price = rs.getDouble("price");

            Product p = new Product(id, name, category, qty, price);
            list.add(p);
        }

        rs.close();
        ps.close();
        conn.close();
        return list;
    }

    // SEARCH: Find products matching the keyword in name or category
    public static ArrayList<Product> searchProducts(String keyword) throws SQLException {
        ArrayList<Product> list = new ArrayList<Product>();
        String sql = "SELECT id, name, category, quantity, price FROM products "
                   + "WHERE name LIKE ? OR category LIKE ? ORDER BY id";

        Connection conn = connect();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, "%" + keyword + "%");
        ps.setString(2, "%" + keyword + "%");
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            int id = rs.getInt("id");
            String name = rs.getString("name");
            String category = rs.getString("category");
            int qty = rs.getInt("quantity");
            double price = rs.getDouble("price");

            Product p = new Product(id, name, category, qty, price);
            list.add(p);
        }

        rs.close();
        ps.close();
        conn.close();
        return list;
    }

    // UPDATE: Edit an existing product using its ID
    public static void updateProduct(Product p) throws SQLException {
        String sql = "UPDATE products SET name = ?, category = ?, quantity = ?, price = ? WHERE id = ?";

        Connection conn = connect();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, p.getName());
        ps.setString(2, p.getCategory());
        ps.setInt(3, p.getQuantity());
        ps.setDouble(4, p.getPrice());
        ps.setInt(5, p.getId());
        ps.executeUpdate();

        ps.close();
        conn.close();
    }

    // DELETE: Remove a product using its ID
    public static void deleteProduct(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";

        Connection conn = connect();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ps.executeUpdate();

        ps.close();
        conn.close();
    }
    public static void resetProductIds() throws SQLException {
    Connection conn = connect();
    Statement stmt = conn.createStatement();

    stmt.executeUpdate("DELETE FROM products");
    stmt.executeUpdate(
        "DELETE FROM sqlite_sequence WHERE name = 'products'"
    );

    stmt.close();
    conn.close();
}
}
