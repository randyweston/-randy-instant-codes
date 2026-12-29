package com.jbntech.automatu.room.entities;

/* JADX INFO: loaded from: classes3.dex */
public class ScheduledUssdEntity {
    String createdAt;
    int defaultSim;
    int id;
    String nextScheduledDate;
    int repeating;
    String repeatingInterval;
    String scheduledDate;
    String updatedAt;
    String ussdDescription;
    String ussdName;
    String ussdOptions;
    String ussdShortCode;

    public ScheduledUssdEntity() {
    }

    public ScheduledUssdEntity(int id, String ussdName, String ussdDescription, String ussdShortCode, String ussdOptions, String scheduledDate, String nextScheduledDate, int repeating, String repeatingInterval, int defaultSim) {
        this.id = id;
        this.ussdName = ussdName;
        this.ussdDescription = ussdDescription;
        this.ussdShortCode = ussdShortCode;
        this.ussdOptions = ussdOptions;
        this.scheduledDate = scheduledDate;
        this.nextScheduledDate = nextScheduledDate;
        this.repeating = repeating;
        this.repeatingInterval = repeatingInterval;
        this.defaultSim = defaultSim;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUssdName() {
        return this.ussdName;
    }

    public void setUssdName(String ussdName) {
        this.ussdName = ussdName;
    }

    public String getUssdDescription() {
        return this.ussdDescription;
    }

    public void setUssdDescription(String ussdDescription) {
        this.ussdDescription = ussdDescription;
    }

    public String getUssdShortCode() {
        return this.ussdShortCode;
    }

    public void setUssdShortCode(String ussdShortCode) {
        this.ussdShortCode = ussdShortCode;
    }

    public String getUssdOptions() {
        return this.ussdOptions;
    }

    public void setUssdOptions(String ussdOptions) {
        this.ussdOptions = ussdOptions;
    }

    public String getScheduledDate() {
        return this.scheduledDate;
    }

    public void setScheduledDate(String scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getNextScheduledDate() {
        return this.nextScheduledDate;
    }

    public void setNextScheduledDate(String nextScheduledDate) {
        this.nextScheduledDate = nextScheduledDate;
    }

    public int getRepeating() {
        return this.repeating;
    }

    public void setRepeating(int repeating) {
        this.repeating = repeating;
    }

    public String getRepeatingInterval() {
        return this.repeatingInterval;
    }

    public void setRepeatingInterval(String repeatingInterval) {
        this.repeatingInterval = repeatingInterval;
    }

    public int getDefaultSim() {
        return this.defaultSim;
    }

    public void setDefaultSim(int defaultSim) {
        this.defaultSim = defaultSim;
    }

    public String getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
