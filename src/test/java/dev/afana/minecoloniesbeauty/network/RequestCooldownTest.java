package dev.afana.minecoloniesbeauty.network;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RequestCooldownTest {
    @Test void continuousRetriesCannotStarveFutureRequests() {
        var limit = new RequestCooldown<Object>(5);
        var player = new Object();
        assertTrue(limit.allow(player, 100));
        for (int tick = 101; tick < 105; tick++) assertFalse(limit.allow(player, tick));
        assertTrue(limit.allow(player, 105));
    }
    @Test void playersAndServicesAreIndependent() {
        var first = new RequestCooldown<Object>(5);
        var second = new RequestCooldown<Object>(5);
        var player = new Object();
        assertTrue(first.allow(player, 100));
        assertTrue(first.allow(new Object(), 100));
        assertTrue(second.allow(player, 100));
        assertFalse(first.allow(player, 100));
    }
    @Test void resetWorldClockDoesNotLockOutPlayer() {
        var limit = new RequestCooldown<Object>(5);
        var player = new Object();
        assertTrue(limit.allow(player, 100));
        assertTrue(limit.allow(player, 0));
        assertFalse(limit.allow(player, 1));
        assertTrue(limit.allow(player, 5));
    }
}
