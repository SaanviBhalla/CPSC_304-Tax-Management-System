package com.govtax.taxmanager.controller;

import com.govtax.taxmanager.repository.DatabaseConnectionHandler;

import org.springframework.web.bind.annotation.*;

import io.github.cdimascio.dotenv.Dotenv;
import oracle.jdbc.proxy.annotation.Post;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.ServiceLoader;

@RestController
@RequestMapping("/api")
public class ApiController {

    @GetMapping("/government/{country}")
    public String fetchGovernment(@PathVariable("country") String country) {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        System.out.println(country);
        databaseConnectionHandler.connect();
        try {
            JSONObject results = databaseConnectionHandler.getDashboard(country);
            System.out.println(results.toString());
            return results.toString();
        } catch (Exception e) {
            databaseConnectionHandler.close();
            return "Error fetching details: " + e.getMessage();
        }
    }


    @GetMapping("/filter/{country}/regions")
    public String fetchGovernmentRegion (@PathVariable("country") String country) {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        System.out.println(country);
        databaseConnectionHandler.connect();
        JSONObject results = null;
        try {
            results = databaseConnectionHandler.getRegionSummary(country);
            System.out.println(results.toString());

        } catch (Exception e) {
            databaseConnectionHandler.close();
            System.out.println("Error fetching details: " + e.getMessage());
        }
        return results.toString();
    }

    @GetMapping("filter/{country}/averageincome")
    public String averageIncomePerTier(@PathVariable("country") String country) {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        System.out.println(country);
        databaseConnectionHandler.connect();
        JSONObject results = null;
        try {
            results = databaseConnectionHandler.getAverageIncomePerTier(country);
            System.out.println(results.toString());
        } catch (Exception e) {
            databaseConnectionHandler.close();
            System.out.println("Error fetching details: " + e.getMessage());
        }
        return results.toString();
    }

    @GetMapping("filter/{country}/averageassets")
    public String averageAssetsPerTier(@PathVariable("country") String country) {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        System.out.println(country);
        databaseConnectionHandler.connect();
        JSONObject results = null;
        try {
            results = databaseConnectionHandler.getAverageAssetsPerTier(country);
            System.out.println(results.toString());
        } catch (Exception e) {
            databaseConnectionHandler.close();
            System.out.println("Error fetching details: " + e.getMessage());
        }
        return results.toString();
    }

    @GetMapping({"/displayTable", "/displayTable/{country}"})
    public String displayTable(@RequestParam String tableName, @PathVariable(required = false) String country) {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        try {
            JSONObject results = databaseConnectionHandler.displayTable(tableName, country);
            System.out.println(results.toString());
            return results.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @PostMapping("/selectQuery")
    public String selectQuery(@RequestBody String filters) {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        try {
            JSONArray filtersArray = new JSONArray(filters);
            List<JSONObject> filtersList = new ArrayList<>();

            for (int i = 0; i < filtersArray.length(); i++) {
                JSONObject filter = filtersArray.getJSONObject(i);
                System.out.println("Filter: " + filter.toString());
                filtersList.add(filter);
            }
            JSONObject results = databaseConnectionHandler.executeSelectQuery(filtersList);
            System.out.println(results.toString());
            return results.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @GetMapping("/filter/taxFiled/{country}")
    public String getTaxFiled(@PathVariable("country") String country) {
        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        try {
            JSONObject results = dbHandler.getTaxPayersByStatus(1, country);
            System.out.println(results.toString());
            return results.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @GetMapping("/filter/taxNotFiled/{country}")
    public String getTaxNotFiled(@PathVariable("country") String country) {
        DatabaseConnectionHandler dbHandler = new DatabaseConnectionHandler();
        try {
            JSONObject results = dbHandler.getTaxPayersByStatus(0, country);
            System.out.println(results.toString());
            return results.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @GetMapping("/managers/{country}/allCompletedProjects")
    public String getManagersWithAllCompletedProjects(@PathVariable("country") String country) {
        DatabaseConnectionHandler databaseConnectionHandler = new DatabaseConnectionHandler();
        databaseConnectionHandler.connect();
        JSONObject results = null;
        try {
            results = databaseConnectionHandler.getManagersWhoCompletedAllProjects(country);
            System.out.println(results.toString());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return results.toString();
    }

    @GetMapping("/login")
    public Boolean login(@RequestParam String country, @RequestParam String password) {
        DatabaseConnectionHandler db = new DatabaseConnectionHandler();
        try {
            boolean success = db.verifyLogin(country, password);
            if (success) {
                System.out.println("{\"status\":\"SUCCESS\"}");
                return success;
            } else {
                System.out.println("{\"status\":\"FAIL\"}");
                return success;
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    @PutMapping("update/{country}/{tpID}/{columnName}/{newValue}")
    public String update(@PathVariable String country, @PathVariable String tpID, @PathVariable String columnName, @PathVariable String newValue) {
        DatabaseConnectionHandler db = new DatabaseConnectionHandler();
        try {
            JSONObject results = db.update(country, tpID, columnName, newValue);
            System.out.println(results.toString());
            return results.toString();
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return "{status: SQL-ERROR}";
        } catch (FkNotPresentAsPkException e) {
            return "{status: FkNotPresentAsPkException}";
        }
    }

}
