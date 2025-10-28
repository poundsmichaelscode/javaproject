/**
 * Motorcycle.java
 * Concrete Motorcycle class implementing Vehicle and MotorVehicle.
 */
public class Motorcycle implements Vehicle, MotorVehicle {
    private String make;
    private String model;
    private int year;
    private int numberOfWheels;
    private MotorcycleType motorcycleType;

    public Motorcycle(String make, String model, int year) {
        setMake(make);
        setModel(model);
        setYear(year);
        this.numberOfWheels = 2; // default
        this.motorcycleType = MotorcycleType.SPORT;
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
    public void setNumberOfWheels(int wheels) {
        if (wheels <= 0) throw new IllegalArgumentException("Number of wheels must be positive.");
        this.numberOfWheels = wheels;
    }

    @Override
    public int getNumberOfWheels() { return numberOfWheels; }

    @Override
    public void setMotorcycleType(MotorcycleType type) {
        if (type == null) throw new IllegalArgumentException("Motorcycle type cannot be null.");
        this.motorcycleType = type;
    }

    @Override
    public MotorcycleType getMotorcycleType() { return motorcycleType; }

    @Override
    public String toString() {
        return String.format("Motorcycle - %s %s (%d) | Wheels: %d | Type: %s",
                make, model, year, numberOfWheels, motorcycleType);
    }
}
