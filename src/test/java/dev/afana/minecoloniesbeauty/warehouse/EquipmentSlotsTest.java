package dev.afana.minecoloniesbeauty.warehouse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EquipmentSlotsTest {
    @Test void existingEquipmentIsReusedInsteadOfAllocatedAgain(){assertEquals(2,EquipmentSlots.find(9,i->i==2));assertEquals(-1,EquipmentSlots.insertionSlot(9,true,i->i==2,i->i==3));}
    @Test void fullInventoryCannotAcceptAnItem(){assertEquals(-1,EquipmentSlots.insertionSlot(9,true,i->false,i->false));}
    @Test void wrongEquipmentTypeCannotEnterEvenAnEmptyInventory(){assertEquals(-1,EquipmentSlots.insertionSlot(9,false,i->false,i->true));}
    @Test void onlyAnEmptyValidBackingSlotIsSelected(){assertEquals(5,EquipmentSlots.insertionSlot(9,true,i->false,i->i==5));}
}
