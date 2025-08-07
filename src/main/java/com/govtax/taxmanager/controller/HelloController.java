package com.govtax.taxmanager.controller;

import com.govtax.taxmanager.TaxManagerApplication;
import com.govtax.taxmanager.repository.DatabaseConnectionHandler;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


@RestController
public class HelloController {
    @GetMapping("/")
    public String hello() {
        Dotenv dotenv = Dotenv.configure().directory("./src/main/java/com/govtax/taxmanager/.env").load();
        return dotenv.get("DB_USER");
    }

    // Effects: Returns a list of all table names in the database.
    @GetMapping("/getTableNames")
    public String tables() {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        databaseConnectionHandler.connect();
        StringBuilder string = new StringBuilder();
        List<String> tables = databaseConnectionHandler.getTableNames();
        for (String tableName : tables) {
            string.append(tableName).append("\n");
        }
        return string.toString();
    }

    // Effects: Drops all tables in the database.
    @PostMapping("/dropTables")
    public String dropTables() {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        databaseConnectionHandler.connect();
        try {
            databaseConnectionHandler.dropTables();
            databaseConnectionHandler.close();
            return "All tables dropped successfully.";
        } catch (Exception e) {
            databaseConnectionHandler.close();
            return "Error dropping tables: " + e.getMessage();
        }
    }

    // Effects: Creates tables in the database if they do not already exist.
    @PostMapping("/createTables")
    public String createTables() {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        databaseConnectionHandler.connect();
        try {
            if (databaseConnectionHandler.initialize()) {
                return "All tables created successfully.";
            }

            return "Tables already exist";
        } catch (Exception e) {
            databaseConnectionHandler.close();
            return "Error dropping tables: " + e.getMessage();
        }
    }

    // Effects: Resets the database by dropping all tables and repopulating them with initial data.
    @PostMapping("/reset")
    public String resetDatabase() {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        databaseConnectionHandler.connect();
        databaseConnectionHandler.dropAndRepopulate();
        return "Database has been reset. Dropping all tables and repopulating them with initial data.";
    }

    // Effects: Returns a list of column names for the specified table.
    @GetMapping("/getColumns")
    public List<String> getColumns(String tableName) {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        databaseConnectionHandler.connect();
        List<String> columns = null;
        try {
            columns = databaseConnectionHandler.getColumnNames(tableName);
            databaseConnectionHandler.close();
            return columns;
        } catch (Exception e) {
            databaseConnectionHandler.close();
        }
        return columns;
    }

    // Effects: Returns data for the specified columns in the specified table.
    @GetMapping("/getData")
    public List<String> getData(String tableName, String columns) {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        databaseConnectionHandler.connect();
        List<String> data = null;
        try {
            data = databaseConnectionHandler.getDataForColumns(tableName, columns.split(","));
            databaseConnectionHandler.close();
        } catch (Exception e) {
            databaseConnectionHandler.close();
        }
        return data;
    }

    // Effects: Inserts a new taxpayer into the specified country's taxpayer table.
    @PostMapping("/insertTaxPayer/{country}")
    public String insertTaxPayer(
            @RequestParam int tpID,
            @RequestParam double income,
            @RequestParam String name,
            @RequestParam int taxFiledStatus,
            @RequestParam String tier,
            @RequestParam double incomePercent,
            @PathVariable String country) {

        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        dbHandler.connect();

        return dbHandler.insertTaxPayer(tpID, income, name, taxFiledStatus, tier, incomePercent, country).toString();
    }

    // Effects: Deletes the taxpayer with the specified tpID from the database for the given country.
    @DeleteMapping("/deleteTaxPayer/{country}")
    public String deleteTaxPayer(@RequestParam int tpID, @PathVariable String country) {
        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        return dbHandler.deleteTaxPayer(tpID, country).toString();
    }

    // Effects: Returns taxpayers' ID whose total asset cost exceeds the given cost threshold for the specified country.
    @GetMapping("/totalAssetCost/{country}")
    public String totalAssetCost(@PathVariable String country, @RequestParam int cost) {
        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        return dbHandler.totalAssetCost(cost, country).toString();
    }

    @PostMapping("/resetOneFile")
    public String resetOneFile() {
        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        String result = dbHandler.resetOneFile();
        return result;
    }
}
