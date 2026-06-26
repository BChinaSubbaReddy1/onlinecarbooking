package com.carbooking.service;

import com.carbooking.dao.CarDAO;
import com.carbooking.model.Car;

import java.sql.SQLException;
import java.util.List;

/**
 * CarService - provides car-browsing operations to the UI layer.
 */
public class CarService {

    private final CarDAO carDAO;

    public CarService() throws SQLException {
        this.carDAO = new CarDAO();
    }

    public List<Car> getAllCars() throws SQLException {
        return carDAO.findAll();
    }

    public List<Car> getAvailableCars() throws SQLException {
        return carDAO.findAvailable();
    }

    public List<Car> getCarsByType(String type) throws SQLException {
        return carDAO.findByType(type);
    }

    public Car getCarById(int id) throws SQLException {
        return carDAO.findById(id);
    }

    public void markUnavailable(int carId) throws SQLException {
        carDAO.setAvailability(carId, false);
    }

    public void markAvailable(int carId) throws SQLException {
        carDAO.setAvailability(carId, true);
    }
}
