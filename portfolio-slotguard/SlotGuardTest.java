import java.time.LocalDate;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class SlotGuardTest {
    static final LocalDate DAY = LocalDate.of(2027, 1, 1);
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    static void reject(Runnable r) { try { r.run(); } catch (IllegalArgumentException | IllegalStateException e) { return; } throw new AssertionError("Expected rejection"); }
    static SlotGuard.Booking b(String id, String room, int start, int end) { return new SlotGuard.Booking(id,room,DAY,start,end); }
    public static void main(String[] args) throws Exception {
        var g = new SlotGuard(); var first = b("a","A",540,570);
        check(g.book(first).equals(first)); check(g.book(first).equals(first));
        reject(() -> g.book(b("a","B",540,570)));
        reject(() -> g.book(b("x","A",555,585)));
        g.book(b("b","A",570,600)); g.book(b("c","B",540,570));
        check(g.list("A",DAY).size()==2); check(g.cancel("a")); check(!g.cancel("a"));
        g.book(b("d","A",540,570)); reject(() -> b("bad","A",541,570));
        var concurrent = new SlotGuard(); var pool = Executors.newFixedThreadPool(8);
        var start = new CountDownLatch(1); var wins = new AtomicInteger();
        var futures = new java.util.ArrayList<Future<?>>();
        for(int i=0;i<32;i++){final int n=i;futures.add(pool.submit(() -> {start.await();try{concurrent.book(b("r"+n,"A",540,570));wins.incrementAndGet();}catch(IllegalStateException expected){}return null;}));}
        start.countDown();for(var f:futures)f.get(5,TimeUnit.SECONDS);pool.shutdown();
        check(wins.get()==1);check(concurrent.list("A",DAY).size()==1);
        System.out.println("SlotGuard: validation, idempotency, intervals, cancellation and 32-request contention tests passed.");
    }
}
