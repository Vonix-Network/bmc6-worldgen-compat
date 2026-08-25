package network.vonix.bmc6worldgencompat;

import network.vonix.bmc6worldgencompat.compat.ArrayListCursor;
import network.vonix.bmc6worldgencompat.compat.IsolatedIteration;
import network.vonix.bmc6worldgencompat.compat.ListCursor;
import network.vonix.bmc6worldgencompat.compat.SharedIteratorProtocol;
import network.vonix.bmc6worldgencompat.compat.SupportedTuple;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicReference;
import java.util.jar.JarFile;
import java.util.zip.ZipEntry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeardifierIsolationTest {
    @Test
    void neoForgeVersionRangeAcceptsPatchUpdatesButRejectsOlderAndMalformed() {
        assertTrue(SupportedTuple.isNeoForgeSupported("26.1.2.93"));
        assertTrue(SupportedTuple.isNeoForgeSupported("26.1.2.94"));
        assertTrue(SupportedTuple.isNeoForgeSupported("26.1.2.100"));
        assertFalse(SupportedTuple.isNeoForgeSupported("26.1.2.92"));
        assertFalse(SupportedTuple.isNeoForgeSupported("26.1.2.93-beta"));
        assertFalse(SupportedTuple.isNeoForgeSupported("+26.1.2.93"));
        assertFalse(SupportedTuple.isNeoForgeSupported("26.1.2.+93"));
        assertFalse(SupportedTuple.isNeoForgeSupported(null));
    }

    @Test
    void emptyCursorDoesNotThrowAndContributesNothing() {
        ArrayListCursor<String> cursor = new ArrayListCursor<>(List.of());
        List<String> seen = new ArrayList<>();
        SharedIteratorProtocol.consumeAndRewind(cursor, seen::add);
        assertEquals(List.of(), seen);
        assertEquals(0, cursor.position());

        List<String> snapshot = IsolatedIteration.snapshotAndRewind(cursor);
        List<String> isolated = new ArrayList<>();
        IsolatedIteration.forEachIsolated(snapshot, isolated::add);
        assertEquals(List.of(), isolated);
    }

    @Test
    void validIterationMatchesSharedProtocolAndIsRepeatable() {
        List<String> items = List.of("piece-a", "piece-b", "junction-c");
        ArrayListCursor<String> cursor = new ArrayListCursor<>(items);

        List<String> first = new ArrayList<>();
        SharedIteratorProtocol.consumeAndRewind(cursor, first::add);
        List<String> second = new ArrayList<>();
        SharedIteratorProtocol.consumeAndRewind(cursor, second::add);
        assertEquals(items, first);
        assertEquals(items, second);

        List<String> snapshot = IsolatedIteration.snapshotAndRewind(cursor);
        List<String> isolatedFirst = new ArrayList<>();
        IsolatedIteration.forEachIsolated(snapshot, isolatedFirst::add);
        List<String> isolatedSecond = new ArrayList<>();
        IsolatedIteration.forEachIsolated(snapshot, isolatedSecond::add);
        assertEquals(items, isolatedFirst);
        assertEquals(items, isolatedSecond);
        assertEquals(items, IsolatedIteration.snapshotAndRewind(new ArrayListCursor<>(items)));
    }

    @Test
    void hasNextThenStolenCursorThrowsNoSuchElementExactlyAsYungsLine144() throws Exception {
        ArrayListCursor<String> cursor = new ArrayListCursor<>(List.of("only"));
        CyclicBarrier afterHasNext = new CyclicBarrier(2);
        CountDownLatch stolen = new CountDownLatch(1);
        AtomicReference<Throwable> nextFailure = new AtomicReference<>();

        Thread consumer = new Thread(() -> {
            try {
                boolean present = cursor.hasNext();
                assertTrue(present);
                afterHasNext.await();
                stolen.await();
                cursor.next();
            } catch (Throwable thrown) {
                nextFailure.set(thrown);
            }
        }, "yungs-shared-cursor");
        Thread thief = new Thread(() -> {
            try {
                afterHasNext.await();
                cursor.next();
                stolen.countDown();
            } catch (Exception thrown) {
                nextFailure.compareAndSet(null, thrown);
                stolen.countDown();
            }
        }, "reentrant-or-parallel-computeDensity");

        consumer.start();
        thief.start();
        consumer.join(5000);
        thief.join(5000);

        assertInstanceOf(NoSuchElementException.class, nextFailure.get());
    }

    @Test
    void isolatedSnapshotSurvivesReentrantDrainOfSharedCursor() {
        List<String> items = List.of("rigid-0", "rigid-1", "junction-0");
        ArrayListCursor<String> shared = new ArrayListCursor<>(items);
        List<String> snapshot = IsolatedIteration.snapshotAndRewind(shared);

        SharedIteratorProtocol.consumeAndRewind(shared, ignored -> {
            if (shared.hasNext()) {
                shared.next();
            }
        });

        List<String> isolated = new ArrayList<>();
        IsolatedIteration.forEachIsolated(snapshot, isolated::add);
        assertEquals(items, isolated);
        assertEquals(0, IsolatedIteration.snapshotAndRewind(new ArrayListCursor<>(List.of())).size());
    }

    @Test
    void unrelatedExceptionsFromValidItemsAreNotSwallowed() {
        List<String> snapshot = IsolatedIteration.snapshotAndRewind(
                new ArrayListCursor<>(List.of("ok", "corrupt-piece"))
        );
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () ->
                IsolatedIteration.forEachIsolated(snapshot, item -> {
                    if (item.startsWith("corrupt")) {
                        throw new IllegalStateException("unrelated terrain state");
                    }
                })
        );
        assertEquals("unrelated terrain state", thrown.getMessage());

        ArrayListCursor<String> shared = new ArrayListCursor<>(List.of("ok", "corrupt-piece"));
        assertThrows(NullPointerException.class, () ->
                SharedIteratorProtocol.consumeAndRewind(shared, item -> {
                    if (item.startsWith("corrupt")) {
                        throw new NullPointerException("malformed transformed data");
                    }
                })
        );
    }

    @Test
    void nullCursorSnapshotIsNullNotEmptySentinel() {
        assertNull(IsolatedIteration.snapshotAndRewind((ListCursor<String>) null));
    }

    @Test
    void evidenceHelperBytecodeMatchesPinnedSha256() throws Exception {
        try (JarFile jar = new JarFile("evidence/input-jars/YungsApi-26.1.2-NeoForge-6.1.1.jar")) {
            ZipEntry entry = jar.getEntry(SupportedTuple.ENHANCED_BEARDIFIER_HELPER);
            assertTrue(entry != null, "helper class missing from evidence JAR");
            try (InputStream in = jar.getInputStream(entry)) {
                byte[] digest = MessageDigest.getInstance("SHA-256").digest(in.readAllBytes());
                StringBuilder hex = new StringBuilder(digest.length * 2);
                for (byte value : digest) {
                    hex.append(String.format("%02x", value));
                }
                assertEquals(SupportedTuple.ENHANCED_BEARDIFIER_HELPER_SHA256, hex.toString());
            }
        }
    }
}
