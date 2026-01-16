package com.example.carwash.models;

import com.google.firebase.Timestamp;

public class TeamMember {
    private String memberId;
    private String teamId;
    private String employeeId;
    private String roleInTeam; // leader, member
    private Timestamp joinedAt;

    public TeamMember() {}

    public TeamMember(String teamId, String employeeId, String roleInTeam) {
        this.teamId = teamId;
        this.employeeId = employeeId;
        this.roleInTeam = roleInTeam;
        this.joinedAt = Timestamp.now();
    }

    // Getters and Setters
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getTeamId() { return teamId; }
    public void setTeamId(String teamId) { this.teamId = teamId; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getRoleInTeam() { return roleInTeam; }
    public void setRoleInTeam(String roleInTeam) { this.roleInTeam = roleInTeam; }
    public Timestamp getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Timestamp joinedAt) { this.joinedAt = joinedAt; }

    @Override
    public String toString() {
        return "TeamMember{" +
                "teamId='" + teamId + '\'' +
                ", employeeId='" + employeeId + '\'' +
                ", role='" + roleInTeam + '\'' +
                '}';
    }
}
