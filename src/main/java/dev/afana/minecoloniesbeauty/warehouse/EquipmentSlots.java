package dev.afana.minecoloniesbeauty.warehouse;
import java.util.function.IntPredicate;
/** Maps equipment views to native inventory slots without allocating item storage. */
public final class EquipmentSlots {
    public static int find(int slots,IntPredicate matches){for(int i=0;i<slots;i++)if(matches.test(i))return i;return -1;}
    public static int insertionSlot(int slots,boolean accepted,IntPredicate installed,IntPredicate emptyAndValid){
        if(!accepted||find(slots,installed)>=0)return -1;
        return find(slots,emptyAndValid);
    }
    private EquipmentSlots(){}
}
