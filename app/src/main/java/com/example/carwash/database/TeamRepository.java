package com.example.carwash.database;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.example.carwash.models.Team;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TeamRepository {
    private FirebaseFirestore db;
    private static final String COLLECTION = "teams";

    public TeamRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public void getAllTeams(OnTeamsLoadedListener listener) {
        db.collection(COLLECTION)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Team> teams = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Team team = document.toObject(Team.class);
                        team.setTeamId(document.getId());
                        teams.add(team);
                    }
                    listener.onTeamsLoaded(teams);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getAvailableTeams(OnTeamsLoadedListener listener) {
        db.collection(COLLECTION)
                .whereEqualTo("isAvailable", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Team> teams = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Team team = document.toObject(Team.class);
                        team.setTeamId(document.getId());
                        teams.add(team);
                    }
                    listener.onTeamsLoaded(teams);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void addTeam(Team team, OnTeamAddedListener listener) {
        Map<String, Object> teamData = new HashMap<>();
        teamData.put("name", team.getName());
        teamData.put("carNumber", team.getCarNumber());
        teamData.put("carPlate", team.getCarPlate());
        teamData.put("isAvailable", true);
        teamData.put("createdAt", System.currentTimeMillis());

        db.collection(COLLECTION)
                .add(teamData)
                .addOnSuccessListener(documentReference -> {
                    team.setTeamId(documentReference.getId());
                    listener.onTeamAdded(team);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void updateTeam(String teamId, Team team, OnTeamUpdatedListener listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", team.getName());
        updates.put("carNumber", team.getCarNumber());
        updates.put("carPlate", team.getCarPlate());

        db.collection(COLLECTION)
                .document(teamId)
                .update(updates)
                .addOnSuccessListener(aVoid -> listener.onTeamUpdated())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void deleteTeam(String teamId, OnTeamDeletedListener listener) {
        db.collection(COLLECTION)
                .document(teamId)
                .delete()
                .addOnSuccessListener(aVoid -> listener.onTeamDeleted())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public interface OnTeamsLoadedListener {
        void onTeamsLoaded(List<Team> teams);
        void onError(String error);
    }

    public interface OnTeamAddedListener {
        void onTeamAdded(Team team);
        void onError(String error);
    }

    public interface OnTeamUpdatedListener {
        void onTeamUpdated();
        void onError(String error);
    }

    public interface OnTeamDeletedListener {
        void onTeamDeleted();
        void onError(String error);
    }
}
