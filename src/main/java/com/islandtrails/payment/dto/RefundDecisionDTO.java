package com.islandtrails.payment.dto;

public class RefundDecisionDTO {

    private String decision; // APPROVE or REJECT
    private String decisionReason;

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getDecisionReason() { return decisionReason; }
    public void setDecisionReason(String decisionReason) { this.decisionReason = decisionReason; }
}
