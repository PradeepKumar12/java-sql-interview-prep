package java8.corejava;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/*
 * Problem: Serialize and validate a shipment status snapshot.
 * Approach: Copy constructor input, mark latest status transient, and rebuild/validate in readObject.
 * Time: O(n) for construction and serialization round trip.
 * Space: O(n) for the n status entries.
 */
public class P120_ShipmentSnapshotSerialization {
    public static final class ShipmentSnapshot implements Serializable {
        private static final long serialVersionUID = 120L;

        private final String trackingId;
        private final List<String> statusHistory;
        private transient String latestStatus;

        public ShipmentSnapshot(String trackingId, List<String> statusHistory) {
            this.trackingId = requireText(trackingId, "Tracking identifier");
            if (statusHistory == null) {
                throw new IllegalArgumentException("Status history must not be null");
            }
            List<String> copy = new ArrayList<String>(statusHistory.size());
            for (String status : statusHistory) {
                copy.add(requireText(status, "Status"));
            }
            this.statusHistory = Collections.unmodifiableList(copy);
            rebuildLatestStatus();
        }

        private static String requireText(String value, String label) {
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException(label + " must not be blank");
            }
            return value.trim();
        }

        private void rebuildLatestStatus() {
            latestStatus = statusHistory.isEmpty()
                    ? null : statusHistory.get(statusHistory.size() - 1);
        }

        private void readObject(ObjectInputStream input)
                throws IOException, ClassNotFoundException {
            input.defaultReadObject();
            if (trackingId == null || trackingId.trim().isEmpty()) {
                throw new InvalidObjectException("Invalid or blank tracking identifier");
            }
            if (statusHistory == null) {
                throw new InvalidObjectException("Status history must not be null");
            }
            for (String status : statusHistory) {
                if (status == null || status.trim().isEmpty()) {
                    throw new InvalidObjectException("Status history contains a blank entry");
                }
            }
            rebuildLatestStatus();
        }

        public String getTrackingId() {
            return trackingId;
        }

        public List<String> getStatusHistory() {
            return statusHistory;
        }

        public Optional<String> getLatestStatus() {
            return Optional.ofNullable(latestStatus);
        }
    }

    public static byte[] serialize(ShipmentSnapshot snapshot)
            throws IOException {
        if (snapshot == null) {
            throw new IllegalArgumentException("Snapshot must not be null");
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ObjectOutputStream output = new ObjectOutputStream(bytes);
        try {
            output.writeObject(snapshot);
        } finally {
            output.close();
        }
        return bytes.toByteArray();
    }

    public static ShipmentSnapshot deserialize(byte[] bytes)
            throws IOException, ClassNotFoundException {
        if (bytes == null) {
            throw new IllegalArgumentException("Serialized bytes must not be null");
        }
        ObjectInputStream input =
                new ObjectInputStream(new ByteArrayInputStream(bytes));
        try {
            Object restored = input.readObject();
            if (!(restored instanceof ShipmentSnapshot)) {
                throw new InvalidObjectException("Unexpected serialized object type");
            }
            return (ShipmentSnapshot) restored;
        } finally {
            input.close();
        }
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected invalid shipment snapshot");
        } catch (IllegalArgumentException expected) {
            // Constructor validation rejected invalid state.
        }
    }

    public static void main(String[] args) throws Exception {
        List<String> input = new ArrayList<String>();
        input.add("CREATED");
        input.add("IN_TRANSIT");
        ShipmentSnapshot original = new ShipmentSnapshot(" SHIP-42 ", input);
        input.clear();

        if (original.getStatusHistory().size() != 2
                || !"SHIP-42".equals(original.getTrackingId())
                || !"IN_TRANSIT".equals(original.getLatestStatus().orElse(null))) {
            throw new AssertionError("Snapshot construction or defensive copy failed");
        }
        ShipmentSnapshot restored = deserialize(serialize(original));
        if (!original.getTrackingId().equals(restored.getTrackingId())
                || !original.getStatusHistory().equals(restored.getStatusHistory())
                || !"IN_TRANSIT".equals(restored.getLatestStatus().orElse(null))) {
            throw new AssertionError("Serialization round trip changed shipment state");
        }
        ShipmentSnapshot empty = new ShipmentSnapshot("SHIP-EMPTY",
                Collections.<String>emptyList());
        if (empty.getLatestStatus().isPresent()) {
            throw new AssertionError("Empty history must have no latest status");
        }

        try {
            original.getStatusHistory().clear();
            throw new AssertionError("Status history must be read-only");
        } catch (UnsupportedOperationException expected) {
            // The serialized snapshot does not expose mutable backing state.
        }
        expectInvalid(new Runnable() {
            public void run() { new ShipmentSnapshot(" ", Collections.<String>emptyList()); }
        });
        expectInvalid(new Runnable() {
            public void run() { new ShipmentSnapshot("SHIP-X", null); }
        });
        expectInvalid(new Runnable() {
            public void run() {
                List<String> invalid = new ArrayList<String>();
                invalid.add("CREATED");
                invalid.add(" ");
                new ShipmentSnapshot("SHIP-X", invalid);
            }
        });

        System.out.println("Shipment=" + restored.getTrackingId()
                + ", history=" + restored.getStatusHistory()
                + ", latest=" + restored.getLatestStatus().get());
        System.out.println("Byte-array round trip, transient cache, defensive copy, empty history, and validation passed");
    }
}
