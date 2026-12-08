// Problem: Classify sealed shipment types using finalized Java 21 pattern matching.
// Approach: Explicitly handle null and unknown objects, then use type and guarded switch patterns.
// Time: O(1) per shipment. Space: O(1) auxiliary per shipment.
package java21.patternmatching;

/**
 * Demonstrates instanceof flow typing and guarded switch patterns in Java 21.
 */
public class P100_ShipmentStatusMatcher {

    public sealed interface Shipment permits TruckShipment, AirShipment, RailShipment {
    }

    public record TruckShipment(String route) implements Shipment {
        public TruckShipment {
            if (route == null || route.trim().isEmpty()) {
                throw new IllegalArgumentException("truck route must not be blank");
            }
            route = route.trim();
        }
    }

    public record AirShipment(String handling) implements Shipment {
        public AirShipment {
            if (handling == null || handling.trim().isEmpty()) {
                throw new IllegalArgumentException("air handling must not be blank");
            }
            handling = handling.trim();
        }
    }

    public record RailShipment(String cargo) implements Shipment {
        public RailShipment {
            if (cargo == null || cargo.trim().isEmpty()) {
                throw new IllegalArgumentException("rail cargo must not be blank");
            }
            cargo = cargo.trim();
        }
    }

    public static String classify(Object shipment) {
        return switch (shipment) {
            case null -> "UNKNOWN";
            case TruckShipment truck -> "Road route: " + truck.route();
            case AirShipment air when "PRIORITY".equalsIgnoreCase(air.handling()) ->
                    "Priority air handling";
            case AirShipment air -> "Air handling: " + air.handling();
            case RailShipment rail -> "Rail freight: " + rail.cargo();
            case Object unknown -> "UNKNOWN";
        };
    }

    public static String classifyWithInstanceof(Object shipment) {
        if (shipment instanceof TruckShipment truck) {
            return "Road route: " + truck.route();
        }
        if (shipment instanceof AirShipment air) {
            return "Air handling: " + air.handling();
        }
        if (shipment instanceof RailShipment rail) {
            return "Rail freight: " + rail.cargo();
        }
        return "UNKNOWN";
    }

    public static void main(String[] args) {
        Object truck = new TruckShipment("DELHI-MUMBAI");
        Object air = new AirShipment("PRIORITY");
        Object rail = new RailShipment("COAL");

        System.out.println(classify(truck));
        System.out.println(classify(air));
        System.out.println(classify(rail));
        System.out.println(classify(null));
        System.out.println("Instanceof edge: " + classifyWithInstanceof(new Object()));

        try {
            new TruckShipment(" ");
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Constructors reject blank routing attributes.
        }
    }
}
