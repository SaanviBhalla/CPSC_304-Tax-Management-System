package com.govtax.taxmanager.repository;
import com.govtax.taxmanager.controller.FkNotPresentAsPkException;
import io.github.cdimascio.dotenv.Dotenv;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        } finally {
            this.close();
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

    public List<String> taxPayerHasResideInGoverns3() {
        List<String> taxPayerHasResideInGoverns3 = new ArrayList<>();
        try {
            if (this.connection == null) {
                this.connect();
            }
            String query = "SELECT * FROM TAXPAYER_HAS_RESIDEIN_GOVERNS3";
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    String tpID = rs.getString("tpID");
                    String income = rs.getString("income");
                    String name = rs.getString("name");
                    int taxFiledStatus = rs.getInt("taxFiledStatus");
                    String tier = rs.getString("tier");
                    double incomePercent = rs.getDouble("incomePercent");
                    String country = rs.getString("country");
                    taxPayerHasResideInGoverns3.add(tpID + ": " + income + ", " + name + ", "
                            + taxFiledStatus + ", " + tier + ", " + incomePercent + ", " + country);
                }
            }
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
        }
        return taxPayerHasResideInGoverns3;
    }


    public JSONObject getTaxPayersByStatus(int status) throws SQLException {
        JSONObject resultJson = new JSONObject();
        if (this.connection == null) {
            this.connect();
        }
        String squery = "SELECT tpID, Name, Income, TaxFiledStatus " +
                "FROM TaxPayer_Has_ResideIn_Governs3 " +
                "WHERE TaxFiledStatus = " + status;
        StringBuilder queryBuilder = new StringBuilder(squery);
        return this.executeQuery(queryBuilder, resultJson);
    }

    public JSONObject insertTaxPayer(int tpID, double income, String name, int taxFiledStatus,
                                     String tier, double incomePercent, String country) {
        JSONObject result = new JSONObject();
        try {
            if (this.connection == null) {
                this.connect();
            }
            String query = "INSERT INTO TaxPayer_Has_ResideIn_Governs3 " +
                    "(tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country) VALUES (" +
                    tpID + ", " +
                    income + ", '" +
                    name + "', " +
                    taxFiledStatus + ", '" +
                    tier + "', " +
                    incomePercent + ", '" +
                    country + "')";

            try (Statement stmt = connection.createStatement()) {
                int rows = stmt.executeUpdate(query);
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

    public JSONObject deleteTaxPayer(int tpID) {
        JSONObject result = new JSONObject();
        try {
            if (this.connection == null) {
                this.connect();
            }
            String query = "DELETE FROM TaxPayer_Has_ResideIn_Governs3 WHERE tpID = " + tpID;
            System.out.println("Executing query: " + query);
            try (Statement stmt = connection.createStatement()) {
                int rows = stmt.executeUpdate(query);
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

//    public JSONObject totalAssetCost(int cost) {
//        JSONObject result = new JSONObject();
//        try {
//            if (this.connection == null) {
//                this.connect();
//            }
//
//            String query = "SELECT tpID, SUM(Cost) AS totalAssetCost " +
//                    "FROM Assets_Have " +
//                    "GROUP BY tpID " +
//                    "HAVING SUM(Cost) > " + cost;
//            Statement stmt = this.connection.createStatement();
//            ResultSet rs = stmt.executeQuery(query);
//
//            while (rs.next()) {
//                int tpID = rs.getInt("tpID");
//                double totalCost = rs.getDouble("totalAssetCost");
//                result.put(String.valueOf(tpID), totalCost);
//            }
//        } catch (SQLException e) {
//            result.put("success", false);
//            result.put("error", e.getMessage());
//        }
//        this.close();
//        return result;
//    }

    public JSONObject totalAssetCost(int cost) {
        JSONObject result = new JSONObject();
        try {
            if (this.connection == null) {
                this.connect();
            }

            String query = "SELECT tpID, SUM(Cost) AS totalAssetCost " +
                    "FROM Assets_Have " +
                    "GROUP BY tpID " +
                    "HAVING SUM(Cost) > " + cost;

            Statement stmt = this.connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int tpID = rs.getInt("tpID");
                double totalCost = rs.getDouble("totalAssetCost");
                result.put(String.valueOf(tpID), totalCost);
            }

            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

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

            List<JSONObject> projects = new ArrayList<>();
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
        this.close();
        return results;
    }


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

    public JSONObject getAverageAssetsPerTier(String country) {
        JSONObject result = new JSONObject();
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
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String tier = rs.getString("tier");
                double avgAssets = rs.getDouble("avgAssetsPerTaxpayer");
                result.put(tier, avgAssets);
            }

            Statement dropStmt = this.connection.createStatement();
            dropStmt.execute(dropViewQuery);

        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        } finally {
            this.close();
        }

        return result;
    }

    public JSONObject displayTable(String tableName, String country) throws SQLException {
        if (this.connection == null) {
            this.connect();
        }
        JSONObject data = new JSONObject();
        String sQuery = "SELECT * FROM " + tableName;
        List<String> validTables = List.of(
                "government", "incometax_gets_pay",
                "project_commences", "projectreport_manages_has",
                "taxpayer_has_residein_governs3"
        );
        if (country != null && validTables.contains(country)) {
            sQuery += " WHERE country = '" + country + "'";
        }
        StringBuilder query = new StringBuilder(sQuery);
        this.close();
        return executeQuery(query, data);
    }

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
        this.close();

        return executeQuery(query, data);
    }

    private JSONObject executeQuery(StringBuilder query, JSONObject data) throws SQLException {
        if (this.connection == null) {
            this.connect();
        }
        Statement statement = this.connection.createStatement();
        ResultSet prs = statement.executeQuery(query.toString());
        JSONArray rows = new JSONArray();

        ResultSetMetaData metaData = prs.getMetaData();
        List<String> columns = new ArrayList<>();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            columns.add(metaData.getColumnName(i));
        }
        data.put("columnNames", columns);;
        while (prs.next()) {
            JSONObject row = new JSONObject();
            for (String column : columns) {
                row.put(column, prs.getObject(column));
            }
            rows.put(row);
        }
        data.put("rows", rows);
        this.close();
        return data;
    }

    public JSONObject getManagersWhoCompletedAllProjects(String country) {
        JSONObject result = new JSONObject();
        String query = String.format(
            "SELECT DISTINCT pc.pID, pc.ManagerName " +
            "FROM Project_Commences pc " +
            "WHERE pc.country = '%s' " +
            "  AND NOT EXISTS ( " +
            "    SELECT p1.pID " +
            "    FROM Project_Commences p1 " +
            "    WHERE p1.country = '%s' AND p1.ManagerName = pc.ManagerName " +
            "    MINUS " +
            "    SELECT pr.pID " +
            "    FROM ProjectReport_Manages_Has pr, Project_Commences p2 " +
            "    WHERE pr.CompletionStatus = 'Completed' " +
            "      AND pr.country = '%s' " +
            "      AND pr.PID = p2.PID " +
            ")",
            country, country, country
        );


        try{
            if (this.connection == null) {
                this.connect();
            }

            StringBuilder query2 = new StringBuilder(query);
            return executeQuery(query2, result);
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());

        } finally {
            this.close();
        }
        return result;
    }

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

    public JSONObject update(String country, String tpID, String columnName,String newValue) throws SQLException, FkNotPresentAsPkException {
        if (this.connection == null) {
            this.connect();
        }

        if (columnName == "COUNTRY") {
            if (!this.checkIfTableHasValue("GOVERNMENT", columnName, newValue)){
                System.out.println(columnName + " does not exist");
                throw new FkNotPresentAsPkException();
            }
        } else if (columnName == "TIER") {
            if (!this.checkIfTableHasValue("TIER", columnName, newValue)){
                System.out.println(columnName + " does not exist");
                throw new FkNotPresentAsPkException();
            }
        }

        JSONObject result = new JSONObject();
        String tableName = "TAXPAYER_HAS_RESIDEIN_GOVERNS3";
        String query = "UPDATE " + tableName + " SET " + columnName + " = ? WHERE COUNTRY = ? AND tpID = ?";
        PreparedStatement ps = this.connection.prepareStatement(query);
        ps.setString(1, newValue);
        ps.setString(2, country);
        ps.setInt(3, Integer.parseInt(tpID));

        int rowsAffected = ps.executeUpdate();
        this.connection.commit();

        result.put("success", rowsAffected > 0);
        result.put("rowsAffected", rowsAffected);

        if (rowsAffected == 0) {
            result.put("message", "No records found for country: " + country);
        }
        this.close();
        return result;
    }

    public boolean checkIfTableHasValue(String tableName, String columnName, String newValue) {
        if (this.connection == null) {
            this.connect();
        }

       String query =  null;

        if (columnName == "COUNTRY") {
            query = "SELECT * FROM " + tableName + " WHERE " + columnName + " = '" + newValue + "'";
        } else if (columnName == "TIER") {
            query = "SELECT * FROM " + tableName + " WHERE " + columnName + " = " + newValue;
        }

        try (PreparedStatement ps = this.connection.prepareStatement(query)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } catch (SQLException e) {
            System.out.println(EXCEPTION_TAG + " SQL error: " + e.getMessage());
            return false;
        } finally {
            this.close();
        }
    }

}

