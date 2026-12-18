import java.time.LocalDate;
import java.util.*;

/** Resource calendar with half-open time intervals. All state changes share one lock. */
public final class SlotGuard {
    public record Booking(String id, String room, LocalDate day, int start, int end) {
        public Booking {
            if (id == null || id.isBlank() || room == null || room.isBlank() || day == null
                || start < 540 || end > 1020 || start >= end || start % 15 != 0 || end % 15 != 0)
                throw new IllegalArgumentException("Invalid booking");
        }
    }
    private record ResourceDay(String room, LocalDate day) {}
    private final Map<String, Booking> byId = new HashMap<>();
    private final Map<ResourceDay, NavigableMap<Integer, Booking>> calendars = new HashMap<>();

    public synchronized Booking book(Booking b) {
        Objects.requireNonNull(b);
        Booking old = byId.get(b.id());
        if (old != null) {
            if (!old.equals(b)) throw new IllegalArgumentException("Request ID conflict");
            return old;
        }
        var key = new ResourceDay(b.room(), b.day());
        var slots = calendars.computeIfAbsent(key, k -> new TreeMap<>());
        var previous = slots.floorEntry(b.start());
        var next = slots.ceilingEntry(b.start());
        if ((previous != null && previous.getValue().end() > b.start()) ||
            (next != null && next.getKey() < b.end()))
            throw new IllegalStateException("Appointment overlaps existing slot");
        slots.put(b.start(), b);
        byId.put(b.id(), b);
        return b;
    }
    public synchronized boolean cancel(String id) {
        Booking b = byId.remove(id);
        if (b == null) return false;
        var key = new ResourceDay(b.room(), b.day());
        var slots = calendars.get(key);
        slots.remove(b.start());
        if (slots.isEmpty()) calendars.remove(key);
        return true;
    }
    public synchronized List<Booking> list(String room, LocalDate day) {
        var slots = calendars.get(new ResourceDay(room, day));
        return slots == null ? List.of() : List.copyOf(slots.values());
    }
}
