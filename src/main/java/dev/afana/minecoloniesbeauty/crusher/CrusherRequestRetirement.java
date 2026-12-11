package dev.afana.minecoloniesbeauty.crusher;

import com.minecolonies.api.colony.requestsystem.request.RequestState;

/** Never cancel a subtree: even a pending child may already represent physical courier cargo. */
public final class CrusherRequestRetirement {
    public static boolean mayCancel(String description, boolean hasParent, boolean hasChildren,
                                    boolean hasDeliveries, RequestState state) {
        if (!CrusherRequests.DESCRIPTION.equals(description) || hasParent || hasChildren || hasDeliveries) return false;
        return state == RequestState.CREATED || state == RequestState.REPORTED
            || state == RequestState.ASSIGNED || state == RequestState.IN_PROGRESS;
    }

    private CrusherRequestRetirement() { }
}
