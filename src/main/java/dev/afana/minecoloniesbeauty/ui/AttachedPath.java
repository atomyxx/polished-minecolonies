package dev.afana.minecoloniesbeauty.ui;

import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.BiPredicate;

/** Parent pointers alone are insufficient: BlockUI sometimes clears children without detaching them. */
public final class AttachedPath {
    public static <T> boolean visible(T source,T root,Function<T,T> parent,Predicate<T> visible,BiPredicate<T,T> contains) {
        for(T node=source;node!=root;) {
            if(node==null || !visible.test(node))return false;
            T owner=parent.apply(node);
            if(owner==null || !contains.test(owner,node))return false;
            node=owner;
        }
        return root!=null;
    }
    private AttachedPath() {}
}
