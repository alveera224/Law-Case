package com.example.demo.dto;

import java.util.List;

public class DashboardStatsDTO {

    private long totalClients;
    private long totalLawyers;
    private long totalCases;
    private long activeCases;
    private long closedCases;
    private long upcomingHearings;
    private List<CaseResponseDTO> recentCases;

    public long getTotalClients() {
        return totalClients;
    }

    public void setTotalClients(long totalClients) {
        this.totalClients = totalClients;
    }

    public long getTotalLawyers() {
        return totalLawyers;
    }

    public void setTotalLawyers(long totalLawyers) {
        this.totalLawyers = totalLawyers;
    }

    public long getTotalCases() {
        return totalCases;
    }

    public void setTotalCases(long totalCases) {
        this.totalCases = totalCases;
    }

    public long getActiveCases() {
        return activeCases;
    }

    public void setActiveCases(long activeCases) {
        this.activeCases = activeCases;
    }

    public long getClosedCases() {
        return closedCases;
    }

    public void setClosedCases(long closedCases) {
        this.closedCases = closedCases;
    }

    public long getUpcomingHearings() {
        return upcomingHearings;
    }

    public void setUpcomingHearings(long upcomingHearings) {
        this.upcomingHearings = upcomingHearings;
    }

    public List<CaseResponseDTO> getRecentCases() {
        return recentCases;
    }

    public void setRecentCases(List<CaseResponseDTO> recentCases) {
        this.recentCases = recentCases;
    }
}
