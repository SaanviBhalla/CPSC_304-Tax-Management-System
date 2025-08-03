package com.govtax.taxmanager.repository;
import com.govtax.taxmanager.Model.Government;
import com.govtax.taxmanager.Model.Project_Commences;
import io.github.cdimascio.dotenv.Dotenv;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

public class DatabaseConnectionHandler {
    private static final Dotenv dotenv = Dotenv.configure()
        .directory("./src/main/java/com/govtax/taxmanager/.env")
        .load();

    private static final String ORACLE_URL = "jdbc:oracle:thin:@dbhost.students.cs.ubc.ca:1522:stu";
    private static final String EXCEPTION_TAG = "[EXCEPTION]";
    private static final String WARNING_TAG = "[WARNING]";
    private static final String username = dotenv.get("DB_USER");
    private static final String password = dotenv.get("DB_PASS");
    private static final String sqlFilePath = "src/main/java/com/govtax/taxmanager/scripts/databaseSetup.sql";
    private static final String dropSqlFilePath = "src/main/java/com/govtax/taxmanager/scripts/dropDatabase.sql";

    private Connection connection = null;

    public DatabaseConnectionHandler() {
        try {
            // Load the Oracle JDBC driver
            // Note that the path could change for new drivers
            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
        }
    }

    public void close() {
        try {
            if (connection != null) {
                connection.close();
                System.out.println("Connection closed");
                connection = null;
            }
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
        }
    }

    public boolean connect() {
        try {
            if (connection != null) {
                connection.close();
            }

            connection = DriverManager.getConnection(ORACLE_URL, username, password);
            connection.setAutoCommit(false);

            System.out.println("\nConnected to Oracle!");
            return true;
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
            return false;
        }
    }

    private void rollbackConnection() {
        try  {
            connection.rollback();
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
        }
    }

    // Effects: Initializes the tables, only to be called once
    public boolean initialize() {
        if (connection != null) {
            this.connect();
        }

        try {
            if (checkIfTablesExist()) {
                System.out.println("Tables already exist");
                return false;
            }
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
        }
        this.createTables();
        System.out.println("tables created and initialized");
        this.close();
        return true;
    }

    private void createTables() {
        System.out.println("create tables called");
        this.executeStatements(sqlFilePath);
    }

    public void dropTables() {
        System.out.println("dropTables called");
        try {
            if (this.checkIfTablesExist()) {
                this.executeStatements(dropSqlFilePath);
            } else {
                System.out.println("No table, drop cannot happen");
            }
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " " + e.getMessage());
        }
        this.close();
    }

    // Effects: Reads the sqlFile and executes SQL commands in the file which creates the table
    private void executeStatements(String sqlFilePath) {
        if (this.connection == null) {
            this.connect();
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(sqlFilePath))) {
            StringBuilder sqlBuilder = new StringBuilder();
            String line;

            // Read the SQL file line by line
            while ((line = reader.readLine()) != null) {
                sqlBuilder.append(line).append("\n");
            }

            // Split SQL statements by semicolon
            String[] sqlStatements = sqlBuilder.toString().split(";");

            // Execute each SQL statement
            try (Statement stmt = connection.createStatement()) {
                for (String sql : sqlStatements) {
                    System.out.println("Executing SQL: " + sql);
                    if (!sql.trim().isEmpty()) {
                        stmt.execute(sql.trim());
                    }
                }
            }


            System.out.println("Table(s) created successfully.");
        } catch (IOException e) {
            System.out.println(DatabaseConnectionHandler.sqlFilePath);
            System.out.println(EXCEPTION_TAG + " Error reading SQL file: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
            rollbackConnection();
        }
    }

    // Effects: Returns true if any tables exist
    private boolean checkIfTablesExist() throws SQLException {
        if (this.connection == null) {
            this.connect();
        }
        DatabaseMetaData metaData = this.connection.getMetaData();
        try (ResultSet tables = metaData.getTables(null, this.connection.getSchema(), null, new String[] {"TABLE"})) {
            return tables.next();
        }
    }

    // Effects: gets the table names from the database. ONLY FOR TESTING
    public List<String> getTableNames() {
        List<String> tableNames = new ArrayList<>();
        try {
            if (this.connection == null) {
                this.connect();
                System.out.println("reconnected");
            }
            DatabaseMetaData metaData = this.connection.getMetaData();
            try (ResultSet tables = metaData.getTables(null, this.connection.getSchema(), null, new String[] {"TABLE"})) {
                while (tables.next()) {
                    tableNames.add(tables.getString("TABLE_NAME"));
                }
            }
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
        }
        this.close();

        return tableNames;
    }

    public boolean getDashboard(String country) {
        JSONObject json = new JSONObject();
        if (this.connection == null) {
            this.connect();
        }

        try {
            // 1. Fetch Government
            String govQuery = String.format("SELECT * FROM Government WHERE country = %s", country);
            ResultSet rs = this.connection.prepareStatement(govQuery).executeQuery();
            Government gov = null;
            if (rs.next()) {
                gov = new Government(
                        rs.getString("country"),
                        rs.getFloat("Budget"),
                        rs.getString("password")
                );
            }

            // 2. Fetch Projects
            List<Project_Commences> projects = new ArrayList<>();
            List<Float> investments = new ArrayList<>();
            String projQuery = String.format("""
                    SELECT pc.pID,
                   pc.ManagerName,
                   pc.StartDate,
                   pc.EstEndDate,
                   pc.InitialInvestment,
                   pc.country,
                   (pc.InitialInvestment + COALESCE(SUM(pr.Investment), 0)) AS totalInvestment
            FROM Project_Commences pc,
                 ProjectReport_Manages_Has pr
            WHERE pc.pID = pr.pID
              AND pc.country = '%s'
            group by pc.pID, pc.ManagerName, pc.StartDate, pc.EstEndDate,
                     pc.InitialInvestment, pc.country""", country);
            ResultSet prs = this.connection.prepareStatement(projQuery).executeQuery();
            while (prs.next()) {
                Project_Commences proj = new Project_Commences(
                        prs.getInt("pID"),
                        prs.getString("ManagerName"),
                        prs.getDate("StartDate"),
                        prs.getDate("EstEndDate"),
                        prs.getFloat("InitialInvestment"),
                        prs.getString("country")
                );
                projects.add(proj);
                investments.add(prs.getFloat("investment"));
            }
            return true;
        } catch (Exception e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
            return false;
        } finally {
            this.close();
        }
    }
  


    public void dropAndRepopulate() {
        this.dropTables();
        this.createTables();
    }

    public List<String> getColumnNames(String tableName) {

        List<String> columnNames = new ArrayList<>();
        try {
            DatabaseMetaData metaData = this.connection.getMetaData();
            try (ResultSet columns = metaData.getColumns(null, this.connection.getSchema(), tableName.toUpperCase(), null)) {
                while (columns.next()) {
                    columnNames.add(columns.getString("COLUMN_NAME"));
                }
            }
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
        }

        return columnNames;

    }

    public List<String> getDataForColumns(String tableName, String[] columns) {
        List<String> results = new ArrayList<>();
        try {
            String columnList = String.join(", ", columns);
            String query = String.format("SELECT %s FROM %s", columnList, tableName);
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                StringBuilder row = new StringBuilder();
                for (String col : columns) {
                    row.append(rs.getString(col)).append(" | ");
                }
                results.add(row.toString());
            }
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
        }
        return results;
    }
}
