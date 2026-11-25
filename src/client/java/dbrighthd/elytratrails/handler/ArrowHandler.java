package dbrighthd.elytratrails.handler;

import dbrighthd.elytratrails.util.ElytraTimeUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import static dbrighthd.elytratrails.config.ConfigManager.getConfig;


public class ArrowHandler {
    public record ArrowData(Vec3 knownPos, float xRot, float yRot, Vec3 nextPosGuess, long tickAdded, Vec3 knownDeltaMovement){}


    public static List<ArrowAndTick> fakeArrows = new ArrayList<>();
    //for those new to the stream, "calc" is slang for "calculate"
    public static void addAndCalcFakeArrow(Projectile arrow, Entity target, ClientLevel level) {
        if(!getConfig().arrowOvershoot)
        {
            return;
        }
       fakeArrows.add(new ArrowAndTick(arrow, target.position().add(0,target.getBbHeight()*0.5,0)));
    }

    public static boolean isArrowInList(Projectile arrow)
    {
        for(ArrowAndTick arrowAndTick : fakeArrows)
        {
            if(arrowAndTick.arrow.getId() == arrow.getId())
            {
                return  true;
            }
        }
        return false;
    }

    public static void tickArrows(float partialTick)
    {
        List<ArrowAndTick> removals = new ArrayList<>();
        long now = ElytraTimeUtil.currentMillis();
        for(ArrowAndTick arrowAndTick : fakeArrows)
        {
            if(arrowAndTick.arrow.getPosition(partialTick).subtract(arrowAndTick.targetPos).normalize().dot(arrowAndTick.arrow.getDeltaMovement().normalize()) > 0 || (now - arrowAndTick.timeAdded) > 100)
            {
                arrowAndTick.arrow.discard();
                removals.add(arrowAndTick);

            }
        }
        fakeArrows.removeIf(removals::contains);

    }


    public static class ArrowAndTick
    {
        Projectile arrow;
        public long timeAdded;
        public Vec3 targetPos;

        public ArrowAndTick(Projectile arrow, Vec3 targetPos)
        {
            this.arrow = arrow;
            timeAdded = ElytraTimeUtil.currentMillis();
            this.targetPos = targetPos;
        }
    }
}
