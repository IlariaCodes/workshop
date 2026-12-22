package org.workshop.service.model;

import java.util.List;

public class VehicleHistoryDTO {

    private List<VisitHistoryDTO> visits;
    private OwnerDTO latestOwner;

    public VehicleHistoryDTO() {
    }

    public VehicleHistoryDTO(
            List<VisitHistoryDTO> visits,
            OwnerDTO latestOwner) {

        this.visits = visits;
        this.latestOwner = latestOwner;
    }

    public List<VisitHistoryDTO> getVisits() {
        return visits;
    }

    public void setVisits(List<VisitHistoryDTO> visits) {
        this.visits = visits;
    }

    public OwnerDTO getLatestOwner() {
        return latestOwner;
    }

    public void setLatestOwner(OwnerDTO latestOwner) {
        this.latestOwner = latestOwner;
    }
}