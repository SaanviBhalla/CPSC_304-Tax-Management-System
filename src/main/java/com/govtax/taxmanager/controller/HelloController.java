package com.govtax.taxmanager.controller;

import com.govtax.taxmanager.TaxManagerApplication;
import com.govtax.taxmanager.repository.DatabaseConnectionHandler;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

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


//    @PostMapping("/government")
//    public String fetchDetails() {
//        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
//        databaseConnectionHandler.connect();
//        try {
//            databaseConnectionHandler.getDashboard(country);
//            databaseConnectionHandler.close();
//            return "Govt details fetched";
//        } catch (Exception e) {
//            databaseConnectionHandler.close();
//            return "Error fetching details: " + e.getMessage();
//        }
//    }

    @PostMapping("/reset")
    public String resetDatabase() {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        databaseConnectionHandler.connect();
        databaseConnectionHandler.dropAndRepopulate();
        return "Database has been reset. Dropping all tables and repopulating them with initial data.";
    }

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
//            return "Error retrieving column names: " + e.getMessage();
        }
        return columns;
    }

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


//    @GetMapping("/taxBracket")
//    public String taxBracket() {
//        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
//        databaseConnectionHandler.connect();
//        StringBuilder string = new StringBuilder();
//        List<String> bracket = databaseConnectionHandler.taxBracket();
//        for (String tableName : bracket) {
//            string.append(tableName).append("\n");
//        }
//        return string.toString();
//    }


    @GetMapping(value = "/filter/taxFiled", produces = "application/json")
    @GetMapping("/filter/taxFiled")
    public String getTaxFiled() {
        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        dbHandler.connect();
        return dbHandler.getTaxPayersByStatus(1).toString();
    }

    @GetMapping("/filter/taxNotFiled")
    public String getTaxNotFiled() {
        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        dbHandler.connect();
        return dbHandler.getTaxPayersByStatus(0).toString();
    }

    @PostMapping("/insertTaxPayer")
    public String insertTaxPayer(
            @RequestParam int tpID,
            @RequestParam double income,
            @RequestParam String name,
            @RequestParam int taxFiledStatus,
            @RequestParam String tier,
            @RequestParam double incomePercent,
            @RequestParam String country) {

        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        dbHandler.connect();

        return dbHandler.insertTaxPayer(tpID, income, name, taxFiledStatus, tier, incomePercent, country).toString();
    }

    @DeleteMapping("/deleteTaxPayer")
    public String deleteTaxPayer(@RequestParam int tpID) {
        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        dbHandler.connect();

        return dbHandler.deleteTaxPayer(tpID).toString();
    }

    @GetMapping("/totalAssetCost")
    public String totalAssetCost(@RequestParam int cost) {
        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        return dbHandler.totalAssetCost(cost).toString();
    }
}
