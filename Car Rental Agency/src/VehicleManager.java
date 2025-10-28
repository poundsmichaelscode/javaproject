import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class VehicleManager {
    private final Scanner scanner;
    private final List<Object> vehicles;

    public VehicleManager() {
        scanner = new Scanner(System.in);
        vehicles = new ArrayList<Object>();
    }

    public static void main(String[] args) {
        VehicleManager app = new VehicleManager();
        app.run();
    }

    private void run() {
        System.out.println("Welcome to Vehicle Manager");
        boolean exit = false;
        while (!exit) {
            printMenu();
            int choice = readInt("Select option: ", 1, 5);
            switch (choice) {
                case 1 -> createCar();
                case 2 -> createMotorcycle();
                case 3 -> createTruck();
                case 4 -> listVehicles();
                case 5 -> {
                    exit = true;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Unknown option. Try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n1) Create Car");
        System.out.println("2) Create Motorcycle");
        System.out.println("3) Create Truck");
        System.out.println("4) List all vehicles");
        System.out.println("5) Exit");
    }

    // ---------- Creation helpers ----------

    private void createCar() {
        System.out.println("\n-- Create Car --");
        String make = readNonEmptyString("Enter make: ");
        String model = readNonEmptyString("Enter model: ");
        int year = readYear("Enter year: ");

        Car car = new Car(make, model, year);

        int doors = readInt("Enter number of doors: ", 1, 6); // sensible limit
        car.setNumberOfDoors(doors);

        System.out.println("Select fuel type:");
        System.out.print(CarVehicle.FuelType.options());
        int fuelChoice = readInt("Choice: ", 1, CarVehicle.FuelType.values().length);
        car.setFuelType(CarVehicle.FuelType.fromOrdinal(fuelChoice));

        vehicles.add(car);
        System.out.println("Car created successfully.");
    }

    private void createMotorcycle() {
        System.out.println("\n-- Create Motorcycle --");
        String make = readNonEmptyString("Enter make: ");
        String model = readNonEmptyString("Enter model: ");
        int year = readYear("Enter year: ");

        Motorcycle m = new Motorcycle(make, model, year);

        int wheels = readInt("Enter number of wheels: ", 1, 4);
        m.setNumberOfWheels(wheels);

        System.out.println("Select motorcycle type:");
        System.out.print(MotorVehicle.MotorcycleType.options());
        int typeChoice = readInt("Choice: ", 1, MotorVehicle.MotorcycleType.values().length);
        m.setMotorcycleType(MotorVehicle.MotorcycleType.fromOrdinal(typeChoice));

        vehicles.add(m);
        System.out.println("Motorcycle created successfully.");
    }

    private void createTruck() {
        System.out.println("\n-- Create Truck --");
        String make = readNonEmptyString("Enter make: ");
        String model = readNonEmptyString("Enter model: ");
        int year = readYear("Enter year: ");

        Truck t = new Truck(make, model, year);

        double capacity = readDouble("Enter cargo capacity in tons (e.g., 1.5): ", 0.0, 1000.0);
        t.setCargoCapacity(capacity);

        System.out.println("Select transmission:");
        System.out.print(TruckVehicle.Transmission.options());
        int transChoice = readInt("Choice: ", 1, TruckVehicle.Transmission.values().length);
        t.setTransmission(TruckVehicle.Transmission.fromOrdinal(transChoice));

        vehicles.add(t);
        System.out.println("Truck created successfully.");
    }

    // ---------- Listing ----------

    private void listVehicles() {
        System.out.println("\n-- Vehicle List --");
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles created yet.");
            return;
        }
        int idx = 1;
        for (Object v : vehicles) {
            System.out.printf("%d) %s%n", idx++, v.toString());
        }
    }

    // ---------- Input & validation utilities ----------

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            if (line != null && !line.trim().isEmpty()) {
                return line.trim();
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                int val = Integer.parseInt(line.trim());
                if (val < min || val > max) {
                    System.out.printf("Value must be between %d and %d. Try again.%n", min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException ex) {
                System.out.println("Invalid integer. Please try again.");
            }
        }
    }

    private double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                double val = Double.parseDouble(line.trim());
                if (val < min || val > max) {
                    System.out.printf("Value must be between %.2f and %.2f. Try again.%n", min, max);
                    continue;
                }
                return val;
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private int readYear(String prompt) {
        int current = LocalDate.now().getYear();
        int minYear = 1886; // earliest modern automobile year
        int maxYear = current + 1;
        return readInt(prompt, minYear, maxYear);
    }
}
