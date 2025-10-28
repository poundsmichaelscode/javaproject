/**
 * TruckVehicle.java
 * Interface for truck-specific behavior.
 */
public interface TruckVehicle {
    void setCargoCapacity(double tons);
    double getCargoCapacity();

    void setTransmission(Transmission transmission);
    Transmission getTransmission();

    enum Transmission {
        MANUAL, AUTOMATIC;

        public static String options() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < values().length; i++) {
                sb.append(String.format("%d) %s%n", i + 1, values()[i]));
            }
            return sb.toString();
        }

        public static Transmission fromOrdinal(int ordinal) {
            return values()[ordinal - 1];
        }
    }
}
