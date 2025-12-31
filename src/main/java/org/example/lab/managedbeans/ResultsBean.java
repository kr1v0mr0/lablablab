package org.example.lab.managedbeans;

import org.example.lab.dao.PointResultDAO;
import org.example.lab.entities.PointResult;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named("resultsBean")
@SessionScoped
public class ResultsBean implements Serializable {

    private List<PointResult> results;

    @Inject
    private PointResultDAO pointResultDAO;

    public void loadResults() {
        System.out.println("=== LOAD RESULTS CALLED ===");
        if (pointResultDAO != null) {
            try {
                this.results = pointResultDAO.findAll();
                System.out.println("Successfully loaded " + (results != null ? results.size() : 0) + " results");
            } catch (Exception e) {
                System.out.println("Error loading results: " + e.getMessage());
                e.printStackTrace();
                this.results = List.of();
            }
        } else {
            System.out.println("ERROR: pointResultDAO is null in ResultsBean");
            this.results = List.of();
        }
    }

    public List<PointResult> getResults() {
        System.out.println("getResults called, results count: " + (results != null ? results.size() : "null"));
        if (results == null) {
            loadResults();
        }
        return results;
    }
}