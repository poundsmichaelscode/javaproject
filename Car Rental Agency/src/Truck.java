/**
 * Truck.java
 * Concrete Truck class implementing Vehicle and TruckVehicle.
 */
public class Truck implements Vehicle, TruckVehicle {
    private String make;
    private String model;
    private int year;
    private double cargoCapacity; // tons
    private Transmission transmission;

    public Truck(String make, String model, int year) {
        setMake(make);
        setModel(model);
        setYear(year);
        this.cargoCapacity = 0.0;
        this.transmission = Transmission.MANUAL;
    }

    @Override
    public String getMake() { return make; }

    @Override
    public String getModel() { return model; }

    @Override
    public int getYear() { return year; }

    @Override
    public void setMake(String make) {
        if (make == null || make.trim().isEmpty()) throw new IllegalArgumentException("Make cannot be empty.");
        this.make = make.trim();
    }

    @Override
    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) throw new IllegalArgumentException("Model cannot be empty.");
        this.model = model.trim();
    }

    @Override
    public void setYear(int year) { this.year = year; }

    @Override
    public void setCargoCapacity(double tons) {
        if (tons < 0) throw new IllegalArgumentException("Cargo capacity cannot be negative.");
        this.cargoCapacity = tons;
    }

    @Override
    public double getCargoCapacity() { return cargoCapacity; }

    @Override
    public void setTransmission(Transmission transmission) {
        if (transmission == null) throw new IllegalArgumentException("Transmission cannot be null.");
        this.transmission = transmission;
    }

    @Override
    public Transmission getTransmission() { return transmission; }

    @Override
    public String toString() {
        return String.format("Truck - %s %s (%d) | Cargo: %.2f tons | Transmission: %s",
                make, model, year, cargoCapacity, transmission);
    }
}
