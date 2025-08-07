package com.govtax.taxmanager.repository;
import com.govtax.taxmanager.controller.FkNotPresentAsPkException;
import io.github.cdimascio.dotenv.Dotenv;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import oracle.jdbc.proxy.annotation.Pre;
import org.json.JSONArray;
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
    private static final String dropOne = "src/main/java/com/govtax/taxmanager/scripts/dropAndRepopulate.sql";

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
        try {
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
                this.close();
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

    // Effects: Creates the tables by reading the sqlFile and executing SQL commands in the file.
    private void createTables() {
        System.out.println("create tables called");
        this.executeStatements(sqlFilePath);
    }

    // Effects: Drops the tables by reading the dropSqlFile and executing SQL commands in the file.
    public void dropTables() {
        if (this.connection == null) {
           this.connect();
        }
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
        } finally {
            this.close();
        }
    }

    // Effects: Returns true if any tables exist
    private boolean checkIfTablesExist() throws SQLException {
        if (this.connection == null) {
            this.connect();
        }
        DatabaseMetaData metaData = this.connection.getMetaData();
        try (ResultSet tables = metaData.getTables(null, this.connection.getSchema(), null, new String[]{"TABLE"})) {
            return tables.next();
        }
    }

    // Effects: gets the table names from the database. ONLY FOR TESTING
    public List<String> getTableNames() {
        if (this.connection == null) {
            this.connect();
        }
        List<String> tableNames = new ArrayList<>();
        try {
            if (this.connection == null) {
                this.connect();
                System.out.println("reconnected");
            }
            DatabaseMetaData metaData = this.connection.getMetaData();
            try (ResultSet tables = metaData.getTables(null, this.connection.getSchema(), null, new String[]{"TABLE"})) {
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

    // Effects: returns taxpayers by their tax filed status. Added as a separate filter query.
    public JSONObject getTaxPayersByStatus(int status, String country) throws SQLException {
        JSONObject resultJson = new JSONObject();
        if (this.connection == null) {
            this.connect();
        }
        String squery = "SELECT tpID, Name, Income, TaxFiledStatus " +
                "FROM TaxPayer_Has_ResideIn_Governs3 " +
                "WHERE TaxFiledStatus = ? " +
                "AND country = ?";
        PreparedStatement preparedStatement = this.connection.prepareStatement(squery);
        preparedStatement.setInt(1, status);
        preparedStatement.setString(2, country);

        return this.executeQuery(preparedStatement, resultJson);
    }

    // Effects: Inserts a taxpayer into the TaxPayer_Has_ResideIn_Governs3 table. Fulfills the INSERT query requirement.
    public JSONObject insertTaxPayer(int tpID, double income, String name, int taxFiledStatus,
                                     String tier, double incomePercent, String country) {
        JSONObject result = new JSONObject();
        try {
            if (this.connection == null) {
                this.connect();
            }
            String query = "INSERT INTO TaxPayer_Has_ResideIn_Governs3 " +
                    "(tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country) VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement stmt = connection.prepareStatement(query)) {
                stmt.setInt(1, tpID);
                stmt.setDouble(2, income);
                stmt.setString(3, name);
                stmt.setInt(4, taxFiledStatus);
                stmt.setString(5, tier);
                stmt.setDouble(6, incomePercent);
                stmt.setString(7, country);

                int rows = stmt.executeUpdate();
                connection.commit();
                result.put("success", rows > 0);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            result.put("success", false);
            String msg = e.getMessage().toLowerCase();
            if (msg.contains("unique") || msg.contains("primary")) {
                result.put("error", "Please choose a unique ID.");
            } else if (msg.contains("ora-02291")) {
                result.put("error", "Please enter a valid country or tier.");
            } else {
                result.put("error", "Integrity constraint violated: " + e.getMessage());
            }
        } catch (SQLException e) {
            result.put("success", false);
            result.put("error", "Database error: " + e.getMessage());
        }
        this.close();
        return result;
    }

    // Effects: Deletes a taxpayer from the TaxPayer_Has_ResideIn_Governs3 table. Fulfills the DELETE query requirement.
    public JSONObject deleteTaxPayer(int tpID, String country) {
        JSONObject result = new JSONObject();
        try {
            if (this.connection == null) {
                this.connect();
            }
            String query = "DELETE FROM TaxPayer_Has_ResideIn_Governs3 WHERE tpID = ? AND country = ?";
            System.out.println("Executing query: " + query);
            try (PreparedStatement stmt = this.connection.prepareStatement(query)) {
                stmt.setInt(1, tpID);
                stmt.setString(2, country);
                int rows = stmt.executeUpdate();
                connection.commit();
                result.put("success", rows > 0);
            }
        } catch (SQLException e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        this.close();
        return result;
    }

    // Effects: Returns the total asset cost for each taxpayer in a given country that exceeds a specified cost.
    // Fulfills the Aggregation with Having and Join query requirement.
    public JSONObject totalAssetCost(int cost, String country) {
        JSONObject result = new JSONObject();
        try {
            if (this.connection == null) {
                this.connect();
            }

            String query = "SELECT ah.tpID, SUM(ah.Cost) AS totalAssetCost " +
                    "FROM Assets_Have ah " +
                    "JOIN TaxPayer_Has_ResideIn_Governs3 tp ON ah.tpID = tp.tpID " +
                    "WHERE tp.country = ? " +
                    "GROUP BY ah.tpID " +
                    "HAVING SUM(ah.Cost) > ?";

            PreparedStatement stmt = this.connection.prepareStatement(query);
            stmt.setString(1, country);
            stmt.setDouble(2, cost);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int tpID = rs.getInt("tpID");
                double totalCost = rs.getDouble("totalAssetCost");
                result.put(String.valueOf(tpID), totalCost);
            }
        } catch (SQLException e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        this.close();
        return result;
    }

    // Effects: Returns a dashboard for a given country, including government budget, project details and links to other requirements.
    public JSONObject getDashboard(String country) {
        if (this.connection == null) {
            this.connect();
        }

        try {
            String govQuery = "SELECT * FROM Government WHERE country =  ?";
            PreparedStatement ps = this.connection.prepareStatement(govQuery);
            ps.setString(1, country);
            ResultSet rs = ps.executeQuery();
            JSONObject data = null;
            if (rs.next()) {
                data = new JSONObject();
                data.put("name", country);
                data.put("budget", rs.getFloat("Budget") );
            } else {
                return null;
            }

            JSONArray projectsArray = new JSONArray();
            String projQuery = """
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
              AND pc.country = ? 
            group by pc.pID, pc.ManagerName, pc.StartDate, pc.EstEndDate,
                     pc.InitialInvestment, pc.country
                     """;
            PreparedStatement preparedStatement = this.connection.prepareStatement(projQuery);
            preparedStatement.setString(1, country);
            ResultSet prs = preparedStatement.executeQuery();
            while (prs.next()) {
                JSONObject proj = new JSONObject();
                proj.put("pID", prs.getInt("pID"));
                proj.put("ManagerName", prs.getString("ManagerName"));
                proj.put("StartDate", prs.getDate("StartDate"));
                proj.put("EstEndDate", prs.getDate("EstEndDate"));
                proj.put("InitialInvestment", prs.getFloat("InitialInvestment"));
                proj.put("country", prs.getString("country"));
                proj.put("totalInvestment", prs.getFloat("totalInvestment"));
                projectsArray.put(proj);
            }
            data.put("projects", projectsArray);
            return data;
        } catch (Exception e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
            return null;
        } finally {
            this.close();
        }
    }

    public void dropAndRepopulate() {
        this.dropTables();
        this.createTables();
    }

    // Effects: returns the Column Names of a table. Fulfills the PROJECTION query requirement.
    public List<String> getColumnNames(String tableName) {
        if (this.connection == null) {
            this.connect();
        }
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
        this.close();
        return columnNames;

    }

    public List<String> getDataForColumns(String tableName, String[] columns) {
        if (this.connection == null) {
            this.connect();
        }
        List<String> results = new ArrayList<>();
        try {
            String columnList = String.join(", ", columns);
            if (!this.checkIfTableExists(tableName) || !this.checkIfColumnsExistInTable(tableName, columns)) {
                return null;
            }
            String query = "SELECT " + columnList + " FROM " + tableName;
            Statement statement = this.connection.createStatement();
            ResultSet rs = statement.executeQuery(query);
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
        this.close();
        return results;
    }

    // Effects: returns taxpayers grouped by their region (tier) for a given country. Fulfills the Aggregation with Group By requirement.
    public JSONObject getRegionSummary(String country) {
        JSONObject groupedResult = new JSONObject();

        String query = """
            SELECT tier, tpID, Name
            FROM TaxPayer_Has_ResideIn_Governs3
            WHERE country = ?
            GROUP BY tier, tpID, Name
        """;

        try {
            if (this.connection == null) {
                this.connect();
            }

            PreparedStatement ps = this.connection.prepareStatement(query);
            ps.setString(1, country);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String region = rs.getString("tier");

                JSONObject taxpayer = new JSONObject();
                taxpayer.put("tpID", rs.getInt("tpID"));
                taxpayer.put("Name", rs.getString("Name"));

                if (!groupedResult.has(region)) {
                    groupedResult.put(region, new JSONArray());
                }
                groupedResult.getJSONArray(region).put(taxpayer);
            }
            this.close();
        }   catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            this.close();
        }
        return groupedResult;
    }

    // Effects: Returns the average income per tier for a given country.
    public JSONObject getAverageIncomePerTier(String country) {
        JSONObject result = new JSONObject();
        String query = """
            SELECT tier, AVG(Income)
            FROM TaxPayer_Has_ResideIn_Governs3
            WHERE country = ?
            GROUP BY tier
        """;
        try {
            if (this.connection == null) {
                this.connect();
            }

            PreparedStatement ps = this.connection.prepareStatement(query);
            ps.setString(1, country);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String bracket = rs.getString("tier");
                double avgIncome = rs.getDouble("AVG(Income)");
                result.put(bracket, avgIncome);
            }

        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        } finally {
            this.close();
        }

        return result;
    }

    // Effects: Returns the average number of assets per taxpayer for each tier in a given country.
    // Fulfills the Nested Aggregation with GROUP BY requirement.
    public JSONObject getAverageAssetsPerTier(String country) {
        JSONObject result = new JSONObject();
        JSONObject result2 = new JSONObject();
        String createViewQuery = """
        CREATE VIEW AssetCountsPerTaxpayer AS
        SELECT tpID, COUNT(*) AS count
        FROM Assets_Have
        GROUP BY tpID
    """;

        String selectQuery = """
        SELECT tp.tier, AVG(ac.count) AS avgAssetsPerTaxpayer
        FROM AssetCountsPerTaxpayer ac
        JOIN TaxPayer_Has_ResideIn_Governs3 tp ON ac.tpID = tp.tpID
        WHERE tp.country = ?
        GROUP BY tp.tier
    """;

        String dropViewQuery = "DROP VIEW AssetCountsPerTaxpayer";

        try {
            if (this.connection == null) {
                this.connect();
            }

            Statement createStmt = this.connection.createStatement();
            createStmt.execute(createViewQuery);

            PreparedStatement ps = this.connection.prepareStatement(selectQuery);
            ps.setString(1, country);
            result2 = executeQuery(ps, result);
//            ResultSet rs = ps.executeQuery();
//
//            while (rs.next()) {
//                String tier = rs.getString("tier");
//                double avgAssets = rs.getDouble("avgAssetsPerTaxpayer");
//                result.put(tier, avgAssets);
//            }
            if (this.connection == null) {
                this.connect();
            }
            Statement dropStmt = this.connection.createStatement();
            dropStmt.execute(dropViewQuery);

        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        } finally {
            this.close();
        }

        return result2;
    }

    // Effects: Displays the contents of a table for a country. Fulfills the PROJECTION query requirement.
    public JSONObject displayTable(String tableName, String country) throws SQLException {
        if (this.connection == null) {
            this.connect();
        }
        JSONObject data = new JSONObject();
        if (!this.checkIfTableExists(tableName)) {
            return null;
        }
        String sQuery = "SELECT * FROM " + tableName;
        List<String> validTables = List.of(
                "GOVERNMENT", "INCOMETAX_GETS_PAY",
                "PROJECT_COMMENCES", "PROJECTREPORT_MANAGES_HAS",
                "TAXPAYER_HAS_RESIDEIN_GOVERNS3"
        );

        PreparedStatement ps = null;
        if (country != null && validTables.contains(tableName.trim().toUpperCase())) {
            sQuery += " WHERE country = ?";
            ps = this.connection.prepareStatement(sQuery);
            ps.setString(1, country);
        } else {
            ps = this.connection.prepareStatement(sQuery);
        }
      
        return executeQuery(ps, data);
    }

    // Effects: Executes a SELECT query with filters provided. Fulfills the SELECT query requirement.
    public JSONObject executeSelectQuery(List<JSONObject> filters) throws SQLException {
        if (this.connection == null) {
            this.connect();
        }
        JSONObject data = new JSONObject();

        StringBuilder query = new StringBuilder("SELECT * FROM PROJECTREPORT_MANAGES_HAS WHERE");

        for (JSONObject filter : filters) {
            String column = filter.getString("column");
            String operator = filter.getString("condition");
            String value = filter.getString("value");


            query.append(" ").append(operator).append(" ").append(column).append(" ").append(value);
        }

        System.out.println("Final Query: " + query);
        PreparedStatement ps = this.connection.prepareStatement(query.toString());
        return executeQuery(ps, data);
    }


    // Effects: Helper method to execute queries.
    private JSONObject executeQuery(PreparedStatement preparedStatement, JSONObject data) throws SQLException {
        if (this.connection == null) {
            this.connect();
        }

        try {
            ResultSet prs = preparedStatement.executeQuery();
            JSONArray rows = new JSONArray();

            ResultSetMetaData metaData = prs.getMetaData();
            List<String> columns = new ArrayList<>();
            for (int i = 1; i <= metaData.getColumnCount(); i++) {
                columns.add(metaData.getColumnName(i));
            }
            data.put("columnNames", columns);

            while (prs.next()) {
                JSONObject row = new JSONObject();
                for (String column : columns) {
                    row.put(column, prs.getObject(column));
                }
                rows.put(row);
            }
            data.put("rows", rows);
            return data;
        } finally {
            this.close();
        }
    }

    // Effects: returns a list of managers who have completed all projects in a given country.
    // Fulfills the Division query requirement.
    public JSONObject getManagersWhoCompletedAllProjects(String country) throws SQLException {
        JSONObject result = new JSONObject();
        String query = "SELECT DISTINCT pc.pID, pc.ManagerName " +
                "FROM Project_Commences pc " +
                "WHERE pc.country = ? " +
                "  AND NOT EXISTS ( " +
                "    SELECT p1.pID " +
                "    FROM Project_Commences p1 " +
                "    WHERE p1.country = ? AND p1.ManagerName = pc.ManagerName " +
                "    MINUS " +
                "    SELECT pr.pID " +
                "    FROM ProjectReport_Manages_Has pr, Project_Commences p2 " +
                "    WHERE pr.CompletionStatus = 'Completed' " +
                "      AND pr.country = ? " +
                "      AND pr.PID = p2.PID " +
                ")";
        if (this.connection == null) {
            this.connect();
        }

        PreparedStatement ps = this.connection.prepareStatement(query);
        ps.setString(1, country);
        ps.setString(2, country);
        ps.setString(3, country);

        return this.executeQuery(ps, result);
    }

    // Effects: Verifies the login credentials for a government user of a country.
    public boolean verifyLogin(String country, String password) {
        if (this.connection == null) {
            this.connect();
        }

        String query = "SELECT password FROM Government WHERE country = ?";

        try  {
            PreparedStatement ps = this.connection.prepareStatement(query);
            ps.setString(1, country.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("password").trim();
                return storedPassword.equals(password.trim());
            } else {
                return false;
            }
        } catch (SQLException e) {
            System.out.println("[EXCEPTION] SQL error: " + e.getMessage());
            return false;
        } finally {
            this.close();
        }
    }

    // Effects: Updates a column in the TaxPayer_Has_ResideIn_Governs3 table for a given country and taxpayer ID.
    // Fulfills the UPDATE query requirement.
    public JSONObject update(String country, String tpID, String columnName,String newValue) throws SQLException, FkNotPresentAsPkException {
        if (this.connection == null) {
            this.connect();
        }

        List<String> validList = List.of("INCOME", "NAME", "TAXFILEDSTATUS", "TIER", "INCOMEPERCENT", "COUNTRY");

        if (!validList.contains(columnName.toUpperCase())) {
            throw new SQLException("Invalid column name: " + columnName);
        }

        if ("COUNTRY".equals(columnName.toUpperCase().trim())) {
            if (!this.checkIfTableHasValue("GOVERNMENT", "COUNTRY", newValue)) {
                throw new FkNotPresentAsPkException();
            }
        } else if ("TIER".equals(columnName.toUpperCase().trim())) {
            if (!this.checkIfTableHasValue("REGIONTYPE", "TIER", newValue)) {
                throw new FkNotPresentAsPkException();
            }
        }

        JSONObject result = new JSONObject();
        String query = "UPDATE TAXPAYER_HAS_RESIDEIN_GOVERNS3 SET " + columnName + " = ? WHERE COUNTRY = ? AND tpID = ?";
        PreparedStatement ps = this.connection.prepareStatement(query);

        String columnType = this.getTypeOfColumnName("TAXPAYER_HAS_RESIDEIN_GOVERNS3", columnName);
        if (columnType != null) {
            if ("STRING".equals(columnType)) {
                ps.setString(1, newValue);
            } else if ("INTEGER".equals(columnType)) {
                ps.setInt(1, Integer.parseInt(newValue));
            } else {
                ps.setDouble(1, Double.parseDouble(newValue));
            }
        }
        ps.setString(2, country);
        ps.setInt(3, Integer.parseInt(tpID));

        int rowsAffected = ps.executeUpdate();
        this.connection.commit();

        result.put("success", rowsAffected > 0);
        result.put("rowsAffected", rowsAffected);
        this.close();
        return result;
    }


    // Effects: Helper method to check if a table has a specific value in a column.
    private boolean checkIfTableHasValue(String tableName, String columnName, String newValue) {
        if (this.connection == null) {
            this.connect();
        }

        if (!this.checkIfTableExists(tableName) || !this.checkIfColumnsExistInTable(tableName, new String[]{columnName})) {
            System.out.println("Checkpoint 1");
            return false;
        }
        System.out.println("Checkpoint 2");
        String query =  "SELECT * FROM " + tableName + " WHERE " + columnName + " = ?";


        try (PreparedStatement ps = this.connection.prepareStatement(query)) {
            if (columnName == "COUNTRY") {
                ps.setString(1, newValue);
            } else if (columnName == "TIER") {
                ps.setInt(1, Integer.parseInt(newValue));
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                System.out.println("Checkpoint 3");
                return true;
            }
            System.out.println("Checkpoint 4");
            return false;
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
            return false;
        } catch (NumberFormatException e) {
            System.out.println(EXCEPTION_TAG + " NumberFormat error: " + e.getMessage());
            return false;
        }
    }

    // Effects: Helper method to get the type of a column in a table.
    private String getTypeOfColumnName(String tableName, String columnName) {
        if (this.connection == null) {
            this.connect();
        }

        if (!this.checkIfColumnsExistInTable(tableName, new String[]{columnName})) {
            return null;
        }

        try {
            DatabaseMetaData dbMetaData = this.connection.getMetaData();
            try (ResultSet columnRS = dbMetaData.getColumns(null, connection.getSchema(),
                    tableName.toUpperCase(), null)) {
                while (columnRS.next()) {
                    if (tableName.equalsIgnoreCase(columnRS.getString("TABLE_NAME"))) {
                        if (columnName.equalsIgnoreCase(columnRS.getString("COLUMN_NAME"))) {
                            switch (columnRS.getString("TYPE_NAME")) {
                                case "NUMBER":
                                case "INTEGER":
                                    return "INTEGER";
                                case "DECIMAL":
                                case "FLOAT":
                                case "DOUBLE":
                                    return "DECIMAL";
                                default:
                                    return "STRING";
                            }
                        }
                    }
                }
                return null;
            }
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
            return null;
        }
    }

    // Effects: Helper method to check if a table exists in the database.
    private boolean checkIfTableExists(String tableName) {

        try {
            if (this.connection == null) {
                this.connect();
            }
            DatabaseMetaData dbMeta = this.connection.getMetaData();
            ResultSet tables = dbMeta.getTables(null, this.connection.getSchema(), null, new String[]{"TABLE"});
            while (tables.next()) {
                if (tableName.equalsIgnoreCase(tables.getString("TABLE_NAME"))) {
                    return true;
                }
            }
            return false;
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
            return false;
        }
    }

    // Effects: Helper method to check if specific columns exist in a table.
    private boolean checkIfColumnsExistInTable(String tableName, String[] columnNames) {
        if (this.connection == null) {
            this.connect();
        }

        try {
            DatabaseMetaData dbMeta = this.connection.getMetaData();
            ResultSet columns = dbMeta.getColumns(null, this.connection.getSchema(),
                                               tableName.toUpperCase(), null);

            List<String> existingColumns = new ArrayList<>();

            while (columns.next()) {
                existingColumns.add(columns.getString("COLUMN_NAME").toUpperCase());
            }

            for (String columnName : columnNames) {
                if (!existingColumns.contains(columnName.toUpperCase())) {
                    return false;
                }
            }
            return true;
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
            return false;
        }
    }

    public String resetOneFile() {
        this.executeStatements(dropOne);
        return "SUCCESS";
    }
}

