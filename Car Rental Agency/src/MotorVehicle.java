/**
 * MotorVehicle.java
 * Interface for motorcycle-specific behavior.
 */
public interface MotorVehicle {
    void setNumberOfWheels(int wheels);
    int getNumberOfWheels();

    void setMotorcycleType(MotorcycleType type);
    MotorcycleType getMotorcycleType();

    enum MotorcycleType {
        SPORT, CRUISER, OFF_ROAD;

        public static String options() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < values().length; i++) {
                sb.append(String.format("%d) %s%n", i + 1, values()[i]));
            }
            return sb.toString();
        }

        public static MotorcycleType fromOrdinal(int ordinal) {
            return values()[ordinal - 1];
        }
    }
}
