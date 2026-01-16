package com.example.carwash.database;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.example.carwash.models.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServiceRepository {
    private FirebaseFirestore db;
    private static final String COLLECTION = "services";

    public ServiceRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public void getAllServices(OnServicesLoadedListener listener) {
        db.collection(COLLECTION)
                .whereEqualTo("isActive", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Service> services = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Service service = document.toObject(Service.class);
                        service.setServiceId(document.getId());
                        services.add(service);
                    }
                    listener.onServicesLoaded(services);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void getServiceById(String serviceId, OnServiceLoadedListener listener) {
        db.collection(COLLECTION)
                .document(serviceId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Service service = documentSnapshot.toObject(Service.class);
                        if (service != null) {
                            service.setServiceId(documentSnapshot.getId());
                            listener.onServiceLoaded(service);
                        } else {
                            listener.onError("Failed to parse service data");
                        }
                    } else {
                        listener.onError("Service not found");
                    }
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void addService(Service service, OnServiceAddedListener listener) {
        Map<String, Object> serviceData = new HashMap<>();
        serviceData.put("type", service.getType());
        serviceData.put("description", service.getDescription());
        serviceData.put("duration", service.getDuration());
        serviceData.put("price", service.getPrice());
        serviceData.put("isActive", true);

        db.collection(COLLECTION)
                .add(serviceData)
                .addOnSuccessListener(documentReference -> {
                    service.setServiceId(documentReference.getId());
                    listener.onServiceAdded(service);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void updateService(String serviceId, Service service, OnServiceUpdatedListener listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("type", service.getType());
        updates.put("description", service.getDescription());
        updates.put("duration", service.getDuration());
        updates.put("price", service.getPrice());

        db.collection(COLLECTION)
                .document(serviceId)
                .update(updates)
                .addOnSuccessListener(aVoid -> listener.onServiceUpdated())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void deleteService(String serviceId, OnServiceDeletedListener listener) {
        db.collection(COLLECTION)
                .document(serviceId)
                .update("isActive", false)
                .addOnSuccessListener(aVoid -> listener.onServiceDeleted())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public interface OnServicesLoadedListener {
        void onServicesLoaded(List<Service> services);
        void onError(String error);
    }

    public interface OnServiceLoadedListener {
        void onServiceLoaded(Service service);
        void onError(String error);
    }

    public interface OnServiceAddedListener {
        void onServiceAdded(Service service);
        void onError(String error);
    }

    public interface OnServiceUpdatedListener {
        void onServiceUpdated();
        void onError(String error);
    }

    public interface OnServiceDeletedListener {
        void onServiceDeleted();
        void onError(String error);
    }
}
