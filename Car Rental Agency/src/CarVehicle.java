/**
 * CarVehicle.java
 * Interface for car-specific behavior.
 */
public interface CarVehicle {
    void setNumberOfDoors(int doors);
    int getNumberOfDoors();

    void setFuelType(FuelType fuel);
    FuelType getFuelType();

    enum FuelType {
        PETROL, DIESEL, ELECTRIC;

        public static String options() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < values().length; i++) {
                sb.append(String.format("%d) %s%n", i + 1, values()[i]));
            }
            return sb.toString();
        }

        public static FuelType fromOrdinal(int ordinal) {
            return values()[ordinal - 1];
        }
    }
}
