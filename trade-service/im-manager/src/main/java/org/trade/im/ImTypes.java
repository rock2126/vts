package org.trade.im;

import java.util.UUID;

final class ImTypes {
    private ImTypes() {}

    record Actor(String tenant, String id, boolean staff, boolean supervisor, String brand) {
        Actor(String tenant, String id, boolean staff, boolean supervisor) {
            this(tenant, id, staff, supervisor, "default");
        }

        boolean guest() {
            return id.startsWith("g:");
        }
    }

    record Session(
            String id,
            String brand,
            String kind,
            String customer,
            String peer,
            String state,
            String agent,
            String language,
            int version,
            long seq,
            String reason,
            long updatedAt) {
        boolean participant(String actor) {
            return customer.equals(actor) || actor.equals(peer);
        }
    }

    record Attachment(String name, String mediaType, int size) {}

    record Message(
            long seq,
            String author,
            String kind,
            String body,
            long createdAt,
            Attachment attachment) {
        Message(long seq, String author, String kind, String body, long createdAt) {
            this(seq, author, kind, body, createdAt, null);
        }
    }

    record ThreadView(
            Session session, java.util.List<Message> messages, long readSeq, long otherReadSeq) {}

    record Faq(
            String id,
            String language,
            String question,
            String answer,
            int revision,
            boolean published,
            String brand) {
        Faq(
                String id,
                String language,
                String question,
                String answer,
                int revision,
                boolean published) {
            this(id, language, question, answer, revision, published, "default");
        }
    }

    record Work(String id, String sessionId, String kind, long seq, int version, String lease) {}

    static String id() {
        return UUID.randomUUID().toString();
    }

    static long now() {
        return System.currentTimeMillis();
    }

    static class Problem extends RuntimeException {
        final int code;

        Problem(int code, String reason) {
            super(reason);
            this.code = code;
        }
    }

    static void require(boolean condition, int code, String reason) {
        if (!condition) throw new Problem(code, reason);
    }

    static String text(String value, int max) {
        require(value != null && !value.isBlank() && value.length() <= max, 400, "INVALID_INPUT");
        return value.strip();
    }

    static String language(String value) {
        return value != null && value.matches("[a-z]{2}(-[A-Z]{2})?") ? value : "en-US";
    }
}
