
package com.jobportal.model;

import java.sql.Date;
import java.sql.Time;

public class Interview {

    private int interviewId;
    private int applicationId;
    private Date interviewDate;
    private Time interviewTime;
    private String interviewMode;
    private String meetingLink;
    private String interviewStatus;

    public Interview(int applicationId, Date interviewDate,
                     Time interviewTime, String interviewMode,
                     String meetingLink) {

        this.applicationId = applicationId;
        this.interviewDate = interviewDate;
        this.interviewTime = interviewTime;
        this.interviewMode = interviewMode;
        this.meetingLink = meetingLink;
        this.interviewStatus = "SCHEDULED";
    }

    public int getInterviewId() {
        return interviewId;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public Date getInterviewDate() {
        return interviewDate;
    }

    public Time getInterviewTime() {
        return interviewTime;
    }

    public String getInterviewMode() {
        return interviewMode;
    }

    public String getMeetingLink() {
        return meetingLink;
    }

    public String getInterviewStatus() {
        return interviewStatus;
    }
}
