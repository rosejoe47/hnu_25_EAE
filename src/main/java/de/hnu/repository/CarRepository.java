package de.hnu.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import de.hnu.data.Car;
import de.hnu.data.CarBrand;
import de.hnu.data.TransmissionType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Transactional
@Repository
public class CarRepository {

    @PersistenceContext
    private EntityManager em;

    public EntityManager getEntityManager() {
        return em;
    }

    public List<Car> getAllCars() {
        return em.createQuery("SELECT c FROM Car c", Car.class).getResultList();
    }

    public List<Car> getCarsByBrand(long brandId) {
        return em.createQuery("SELECT c FROM Car c WHERE c.brand.id = :brandId", Car.class)
                .setParameter("brandId", brandId)
                .getResultList();
    }

    public Car getCarById(long id) {
        return em.find(Car.class, id);
    }

    public CarBrand getCarBrandById(long id) {
        return em.find(CarBrand.class, id);
    }

    public long getCarCountByName(String name) {
        // Check if brand already exists to avoid duplicates
        Long count = em.createQuery("SELECT COUNT(b) FROM CarBrand b WHERE b.name = :name", Long.class)
                .setParameter("name", name)
                .getSingleResult();
        return count;
    }

    public long getCarCountByPlateNumber(String plateNumber) {
        Long count = em.createQuery("SELECT COUNT(c) FROM Car c WHERE c.plateNumber = :plate", Long.class)
                .setParameter("plate", plateNumber)
                .getSingleResult();
        return count;
    }

    public CarBrand createCarBrand(String name) {
        CarBrand newBrand = new CarBrand(name);
        em.persist(newBrand);
        return newBrand;
    }

    public Car createCar(CarBrand brand, String modelName, String plateNumber, int manufactureYear,
            int engineCC,
            int seatCount,
            boolean hasNavigation,
            TransmissionType transmission,
            BigDecimal pricePerHour,
            BigDecimal pricePerDay) {
        Car newCar = new Car(
                modelName,
                plateNumber,
                manufactureYear,
                engineCC,
                seatCount,
                hasNavigation,
                transmission,
                pricePerHour,
                pricePerDay);
        newCar.setBrand(brand);
        em.persist(newCar);
        return newCar;
    }

    public void updateCar(Car car) {
        em.merge(car);
    }

    public void deleteCar(Car car) {
        em.remove(car);
    }

    public void updateCarFeatures(Car car, List<String> features) {
        car.getOtherFeatures().clear();
        car.getOtherFeatures().addAll(features);
        em.merge(car);
    }

    public void addCarFeature(Car car, String feature) {
        car.addFeature(feature);
        em.merge(car);
    }

    public void removeCarFeature(Car car, String feature) {
        car.getOtherFeatures().remove(feature);
        em.merge(car);
    }
}
