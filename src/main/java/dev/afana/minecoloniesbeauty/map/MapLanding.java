package dev.afana.minecoloniesbeauty.map;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import java.util.Optional;
public final class MapLanding {
    public static Optional<BlockPos> find(ServerLevel world,ServerPlayer player,BlockPos target){
        for(var offset:LandingOffsets.NEARBY){
                var feet=target.offset(offset.x(),offset.y(),offset.z());
                if(feet.getY()<=world.getMinBuildHeight()||feet.getY()+2>=world.getMaxBuildHeight()||!world.getWorldBorder().isWithinBounds(feet))continue;
                // Load only chunks in the bounded search area, never coordinates supplied as arbitrary destinations.
                world.getChunk(feet.getX()>>4,feet.getZ()>>4);
                var floor=world.getBlockState(feet.below());
                if(!floor.isFaceSturdy(world,feet.below(),Direction.UP)||hazard(world,feet.below())||hazard(world,feet)||hazard(world,feet.above()))continue;
                if(!world.getFluidState(feet).isEmpty()||!world.getFluidState(feet.above()).isEmpty())continue;
                AABB box=player.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(feet.getX()+.5,feet.getY(),feet.getZ()+.5);
                if(world.getWorldBorder().isWithinBounds(box)&&world.noCollision(player,box))return Optional.of(feet);
            }
        return Optional.empty();
    }
    private static boolean hazard(ServerLevel world,BlockPos pos){
        var s=world.getBlockState(pos);
        return s.is(Blocks.LAVA)||s.is(Blocks.FIRE)||s.is(Blocks.SOUL_FIRE)||s.is(Blocks.MAGMA_BLOCK)||s.is(Blocks.CACTUS)||s.is(Blocks.SWEET_BERRY_BUSH)||s.is(Blocks.WITHER_ROSE)||s.is(Blocks.POWDER_SNOW)||s.is(Blocks.CAMPFIRE)||s.is(Blocks.SOUL_CAMPFIRE)||s.is(Blocks.NETHER_PORTAL)||s.is(Blocks.END_PORTAL);
    }
    private MapLanding(){}
}
