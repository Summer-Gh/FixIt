package com.fixit.backend.dto;

public class DashboardStatistiquesResponse {

    private long totalSignalements;
    private long signalementsEnAttente;
    private long signalementsAcceptes;
    private long signalementsEnCours;
    private long signalementsResolus;
    private long signalementsRejetes;

    private long totalInterventions;
    private long interventionsEnAttente;
    private long interventionsEnCours;
    private long interventionsTerminees;

    private long resolutionsConfirmees;
    private long resolutionsContestees;

    public DashboardStatistiquesResponse(
            long totalSignalements,
            long signalementsEnAttente,
            long signalementsAcceptes,
            long signalementsEnCours,
            long signalementsResolus,
            long signalementsRejetes,
            long totalInterventions,
            long interventionsEnAttente,
            long interventionsEnCours,
            long interventionsTerminees,
            long resolutionsConfirmees,
            long resolutionsContestees) {

        this.totalSignalements = totalSignalements;
        this.signalementsEnAttente = signalementsEnAttente;
        this.signalementsAcceptes = signalementsAcceptes;
        this.signalementsEnCours = signalementsEnCours;
        this.signalementsResolus = signalementsResolus;
        this.signalementsRejetes = signalementsRejetes;

        this.totalInterventions = totalInterventions;
        this.interventionsEnAttente = interventionsEnAttente;
        this.interventionsEnCours = interventionsEnCours;
        this.interventionsTerminees = interventionsTerminees;

        this.resolutionsConfirmees = resolutionsConfirmees;
        this.resolutionsContestees = resolutionsContestees;
    }

    public long getTotalSignalements() {
        return totalSignalements;
    }

    public long getSignalementsEnAttente() {
        return signalementsEnAttente;
    }

    public long getSignalementsAcceptes() {
        return signalementsAcceptes;
    }

    public long getSignalementsEnCours() {
        return signalementsEnCours;
    }

    public long getSignalementsResolus() {
        return signalementsResolus;
    }

    public long getSignalementsRejetes() {
        return signalementsRejetes;
    }

    public long getTotalInterventions() {
        return totalInterventions;
    }

    public long getInterventionsEnAttente() {
        return interventionsEnAttente;
    }

    public long getInterventionsEnCours() {
        return interventionsEnCours;
    }

    public long getInterventionsTerminees() {
        return interventionsTerminees;
    }

    public long getResolutionsConfirmees() {
        return resolutionsConfirmees;
    }

    public long getResolutionsContestees() {
        return resolutionsContestees;
    }
}