package com.govtax.taxmanager.controller;

import com.govtax.taxmanager.repository.DatabaseConnectionHandler;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.*;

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
}
