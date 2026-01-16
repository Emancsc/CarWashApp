package com.example.carwash.database;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.example.carwash.models.Car;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarRepository {
    private FirebaseFirestore db;
    private static final String COLLECTION = "cars";

    public CarRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public void getUserCars(String userId, OnCarsLoadedListener listener) {
        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Car> cars = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Car car = document.toObject(Car.class);
                        car.setCarId(document.getId());
                        cars.add(car);
                    }
                    listener.onCarsLoaded(cars);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void addCar(Car car, OnCarAddedListener listener) {
        Map<String, Object> carData = new HashMap<>();
        carData.put("userId", car.getUserId());
        carData.put("brand", car.getBrand());
        carData.put("model", car.getModel());
        carData.put("year", car.getYear());
        carData.put("color", car.getColor());
        carData.put("plateNumber", car.getPlateNumber());
        carData.put("carType", car.getCarType());
        carData.put("createdAt", System.currentTimeMillis());

        db.collection(COLLECTION)
                .add(carData)
                .addOnSuccessListener(documentReference -> {
                    car.setCarId(documentReference.getId());
                    listener.onCarAdded(car);
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void updateCar(String carId, Car car, OnCarUpdatedListener listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("brand", car.getBrand());
        updates.put("model", car.getModel());
        updates.put("year", car.getYear());
        updates.put("color", car.getColor());
        updates.put("plateNumber", car.getPlateNumber());
        updates.put("carType", car.getCarType());

        db.collection(COLLECTION)
                .document(carId)
                .update(updates)
                .addOnSuccessListener(aVoid -> listener.onCarUpdated())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void deleteCar(String carId, OnCarDeletedListener listener) {
        db.collection(COLLECTION)
                .document(carId)
                .delete()
                .addOnSuccessListener(aVoid -> listener.onCarDeleted())
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public interface OnCarsLoadedListener {
        void onCarsLoaded(List<Car> cars);
        void onError(String error);
    }

    public interface OnCarAddedListener {
        void onCarAdded(Car car);
        void onError(String error);
    }

    public interface OnCarUpdatedListener {
        void onCarUpdated();
        void onError(String error);
    }

    public interface OnCarDeletedListener {
        void onCarDeleted();
        void onError(String error);
    }
}
