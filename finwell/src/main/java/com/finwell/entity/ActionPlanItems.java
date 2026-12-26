package com.finwell.entity;

import java.sql.Date;

/**
 * Entity mapping for the {@code action_plan_items} table.
 * Statuses: PENDING, IN_PROGRESS, DONE.
 */
public class ActionPlanItems {

    private long itemId;
    private long planId;
    private String description;
    private Date dueDate;
    private String status;

    public ActionPlanItems() {
    }

    public ActionPlanItems(long itemId, long planId, String description,
                           Date dueDate, String status) {
        this.itemId = itemId;
        this.planId = planId;
        this.description = description;
        this.dueDate = dueDate;
        this.status = status;
    }

    public long getItemId() {
        return itemId;
    }

    public void setItemId(long itemId) {
        this.itemId = itemId;
    }

    public long getPlanId() {
        return planId;
    }

    public void setPlanId(long planId) {
        this.planId = planId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ActionPlanItems{" +
                "itemId=" + itemId +
                ", planId=" + planId +
                ", description='" + description + '\'' +
                ", dueDate=" + dueDate +
                ", status='" + status + '\'' +
                '}';
    }
}
