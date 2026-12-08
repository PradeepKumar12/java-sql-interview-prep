package java8.corejava;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/*
 * Problem: Preserve an audit snapshot despite caller mutation of its inputs or outputs.
 * Approach: Copy the map and payload at both object boundaries and expose a read-only map.
 * Time: O(n + m) to construct or copy a bundle with n metadata entries and m payload bytes.
 * Space: O(n + m) for the immutable snapshot.
 */
public class P025_ImmutableAuditBundle {
    public static final class AuditBundle {
        private final String auditId;
        private final Map<String, String> metadata;
        private final byte[] payload;

        public AuditBundle(String auditId, Map<String, String> metadata, byte[] payload) {
            if (auditId == null || auditId.trim().isEmpty()) {
                throw new IllegalArgumentException("Audit identifier must not be blank");
            }
            if (metadata == null) {
                throw new IllegalArgumentException("Metadata must not be null");
            }
            if (payload == null) {
                throw new IllegalArgumentException("Payload must not be null");
            }
            this.auditId = auditId.trim();
            this.metadata = Collections.unmodifiableMap(new HashMap<String, String>(metadata));
            this.payload = Arrays.copyOf(payload, payload.length);
        }

        public String getAuditId() {
            return auditId;
        }

        public Map<String, String> getMetadata() {
            return metadata;
        }

        public byte[] getPayload() {
            return Arrays.copyOf(payload, payload.length);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof AuditBundle)) {
                return false;
            }
            AuditBundle that = (AuditBundle) other;
            return auditId.equals(that.auditId)
                    && metadata.equals(that.metadata)
                    && Arrays.equals(payload, that.payload);
        }

        @Override
        public int hashCode() {
            int result = Objects.hash(auditId, metadata);
            return 31 * result + Arrays.hashCode(payload);
        }

        @Override
        public String toString() {
            return "AuditBundle{auditId='" + auditId + "', metadata=" + metadata
                    + ", payload=" + Arrays.toString(payload) + '}';
        }
    }

    private static void expectInvalid(String auditId, Map<String, String> metadata, byte[] payload) {
        try {
            new AuditBundle(auditId, metadata, payload);
            throw new AssertionError("Expected invalid audit bundle input");
        } catch (IllegalArgumentException expected) {
            // Invalid construction must fail before an object is published.
        }
    }

    public static void main(String[] args) {
        Map<String, String> inputMetadata = new HashMap<String, String>();
        inputMetadata.put("owner", "payments");
        inputMetadata.put("region", "west");
        byte[] inputPayload = {1, 2, 3};
        AuditBundle bundle = new AuditBundle(" AUD-100 ", inputMetadata, inputPayload);

        inputMetadata.put("owner", "changed");
        inputMetadata.remove("region");
        inputPayload[0] = 9;
        byte[] returnedPayload = bundle.getPayload();
        returnedPayload[1] = 9;

        if (!"payments".equals(bundle.getMetadata().get("owner"))
                || !"west".equals(bundle.getMetadata().get("region"))
                || !Arrays.equals(new byte[] {1, 2, 3}, bundle.getPayload())
                || !"AUD-100".equals(bundle.getAuditId())) {
            throw new AssertionError("Caller mutation changed the audit snapshot");
        }
        try {
            bundle.getMetadata().put("new", "value");
            throw new AssertionError("Metadata view must be read-only");
        } catch (UnsupportedOperationException expected) {
            // The unmodifiable view prevents mutation through the accessor.
        }

        AuditBundle emptyBundle = new AuditBundle("AUD-EMPTY",
                Collections.<String, String>emptyMap(), new byte[0]);
        if (emptyBundle.getMetadata().size() != 0 || emptyBundle.getPayload().length != 0) {
            throw new AssertionError("Empty metadata and payload must be supported");
        }
        AuditBundle equivalent = new AuditBundle("AUD-100", bundle.getMetadata(), bundle.getPayload());
        if (!bundle.equals(equivalent) || bundle.hashCode() != equivalent.hashCode()) {
            throw new AssertionError("Value equality must include array contents");
        }
        expectInvalid(null, Collections.<String, String>emptyMap(), new byte[0]);
        expectInvalid("  ", Collections.<String, String>emptyMap(), new byte[0]);
        expectInvalid("AUD-NULL-MAP", null, new byte[0]);
        expectInvalid("AUD-NULL-PAYLOAD", Collections.<String, String>emptyMap(), null);

        System.out.println("Snapshot: " + bundle);
        System.out.println("Input/accessor mutations, read-only metadata, empty values, equality, and null/blank validation passed");
    }
}
