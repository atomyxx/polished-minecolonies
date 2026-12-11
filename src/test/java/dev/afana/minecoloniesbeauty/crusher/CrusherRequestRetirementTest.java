package dev.afana.minecoloniesbeauty.crusher;

import com.minecolonies.api.colony.requestsystem.request.RequestState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CrusherRequestRetirementTest {
    @Test void noNativeOrComposterRequestIsCancelled() {
        for (var state : RequestState.values()) {
            assertFalse(CrusherRequestRetirement.mayCancel("com.minecolonies.coremod.request.compostable", false, false, false, state));
            assertFalse(CrusherRequestRetirement.mayCancel("com.minecolonies.coremod.request.stacklist", false, false, false, state));
        }
    }
    @Test void everyLinkedOrDeliveredRequestIsAllowedToDrain() {
        for (var state : RequestState.values()) for (int flags = 1; flags < 8; flags++)
            assertFalse(CrusherRequestRetirement.mayCancel(CrusherRequests.DESCRIPTION,
                (flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, state));
    }
    @Test void onlyUnlinkedPreDeliveryRootsCanBeRetired() {
        for (var state : RequestState.values()) {
            boolean expected = state == RequestState.CREATED || state == RequestState.REPORTED
                || state == RequestState.ASSIGNED || state == RequestState.IN_PROGRESS;
            assertEquals(expected, CrusherRequestRetirement.mayCancel(CrusherRequests.DESCRIPTION, false, false, false, state));
        }
    }
}
