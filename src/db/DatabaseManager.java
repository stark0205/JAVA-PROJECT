package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// singleton class to manage SQLite database via JDBC
public class DatabaseManager
{
    private static DatabaseManager instance;
    private Connection connection;

    private static final String DB_URL = "jdbc:sqlite:token_system.db";

    // private constructor (singleton pattern)
    private DatabaseManager()
    {
        connect();
        createTables();
    }

    // get the singleton instance
    public static synchronized DatabaseManager getInstance()
    {
        if (instance == null)
        {
            instance = new DatabaseManager();
        }
        return instance;
    }

    // establish connection to SQLite database
    private void connect()
    {
        try
        {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Database connected: " + DB_URL);
        }
        catch (ClassNotFoundException e)
        {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
        }
        catch (SQLException e)
        {
            System.err.println("Database connection failed: " + e.getMessage());
        }
    }

    // create tables if they don't exist
    private void createTables()
    {
        String customersTable =
            "CREATE TABLE IF NOT EXISTS customers (" +
            "    id    INTEGER PRIMARY KEY AUTOINCREMENT," +
            "    name  TEXT NOT NULL," +
            "    phone TEXT DEFAULT 'N/A'" +
            ")";

        String tokensTable =
            "CREATE TABLE IF NOT EXISTS tokens (" +
            "    id            INTEGER PRIMARY KEY AUTOINCREMENT," +
            "    token_id      TEXT NOT NULL," +
            "    type          TEXT NOT NULL," +
            "    purpose       TEXT NOT NULL," +
            "    customer_name TEXT NOT NULL," +
            "    counter       TEXT NOT NULL," +
            "    duration      TEXT NOT NULL," +
            "    served_time   TEXT NOT NULL," +
            "    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")";

        try (Statement stmt = connection.createStatement())
        {
            stmt.execute(customersTable);
            stmt.execute(tokensTable);
            System.out.println("Database tables ready.");
        }
        catch (SQLException e)
        {
            System.err.println("Table creation failed: " + e.getMessage());
        }
    }

    // insert a served token record into the database
    public synchronized void insertToken(String[] record)
    {
        String sql = "INSERT INTO tokens (token_id, type, purpose, customer_name, counter, duration, served_time) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql))
        {
            pstmt.setString(1, record[0]); // token_id
            pstmt.setString(2, record[1]); // type
            pstmt.setString(3, record[2]); // purpose
            pstmt.setString(4, record[3]); // customer_name
            pstmt.setString(5, record[4]); // counter
            pstmt.setString(6, record[5]); // duration
            pstmt.setString(7, record[6]); // served_time
            pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            System.err.println("Failed to insert token: " + e.getMessage());
        }
    }

    // retrieve all served token records from the database
    public synchronized List<String[]> getAllTokens()
    {
        List<String[]> tokens = new ArrayList<>();
        String sql = "SELECT token_id, type, purpose, customer_name, counter, duration, served_time "
                   + "FROM tokens ORDER BY id DESC LIMIT 50";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql))
        {
            while (rs.next())
            {
                String[] row = new String[]
                {
                    rs.getString("token_id"),
                    rs.getString("type"),
                    rs.getString("purpose"),
                    rs.getString("customer_name"),
                    rs.getString("counter"),
                    rs.getString("duration"),
                    rs.getString("served_time")
                };
                tokens.add(row);
            }
        }
        catch (SQLException e)
        {
            System.err.println("Failed to fetch tokens: " + e.getMessage());
        }
        return tokens;
    }

    // insert a customer into the database
    public synchronized void insertCustomer(String name, String phone)
    {
        String sql = "INSERT INTO customers (name, phone) VALUES (?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql))
        {
            pstmt.setString(1, name);
            pstmt.setString(2, phone);
            pstmt.executeUpdate();
        }
        catch (SQLException e)
        {
            System.err.println("Failed to insert customer: " + e.getMessage());
        }
    }

    // retrieve all customers from the database
    public synchronized List<String[]> getAllCustomers()
    {
        List<String[]> customers = new ArrayList<>();
        String sql = "SELECT id, name, phone FROM customers ORDER BY id DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql))
        {
            while (rs.next())
            {
                String[] row = new String[]
                {
                    String.valueOf(rs.getInt("id")),
                    rs.getString("name"),
                    rs.getString("phone")
                };
                customers.add(row);
            }
        }
        catch (SQLException e)
        {
            System.err.println("Failed to fetch customers: " + e.getMessage());
        }
        return customers;
    }

    // close the database connection
    public synchronized void close()
    {
        try
        {
            if (connection != null && !connection.isClosed())
            {
                connection.close();
                System.out.println("Database connection closed.");
            }
        }
        catch (SQLException e)
        {
            System.err.println("Failed to close database: " + e.getMessage());
        }
    }
}
