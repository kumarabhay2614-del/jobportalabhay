
package com.jobportal.model;

import java.sql.Date;

public class Placement {

    private int placementId;
    private int applicationId;
    private double offeredSalary;
    private Date joiningDate;
    private String placementStatus;

    public Placement(int applicationId, double offeredSalary,
                     Date joiningDate, String placementStatus) {

        this.applicationId = applicationId;
        this.offeredSalary = offeredSalary;
        this.joiningDate = joiningDate;
        this.placementStatus = placementStatus;
    }

    public int getPlacementId() {
        return placementId;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public double getOfferedSalary() {
        return offeredSalary;
    }

    public Date getJoiningDate() {
        return joiningDate;
    }

    public String getPlacementStatus() {
        return placementStatus;
    }
}
