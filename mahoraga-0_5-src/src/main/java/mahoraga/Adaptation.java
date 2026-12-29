package mahoraga;

import net.minecraft.entity.player.EntityPlayerMP;

public class Adaptation {
    public static final int STEP = 5, MAX = 70, HITS_TO_MAX = MAX / STEP;

    /**
     * Registers an exposure and returns the damage that gets through.
     * instant: a separate hit; otherwise continuous damage, counted once every 3 seconds.
     */
    public static double apply(EntityPlayerMP p, State s, Damage type, double amount, boolean instant) {
        int i = type.ordinal();
        double result = s.percent(i) >= MAX ? amount * 0.05 : amount;
        int last = s.lastExposure[i], now = p.ticksExisted;
        if (!instant && last != 0 && now >= last && now - last < 60) return result;
        s.lastExposure[i] = now;
        boolean gain = false;
        if (s.exposures[i] < HITS_TO_MAX) {
            s.exposures[i]++;
            int pct = s.percent(i);
            gain = pct >= MAX;
            // The banner only for the start and the completion; the panel shows the rest.
            if (s.exposures[i] == 1 || gain) MahoragaMod.net.sendTo(Packets.Fx.notice(i, pct), p);
            p.worldObj.playSoundAtEntity(p, "random.orb", 0.4F, 0.5F);
        } else if (s.stacks[i] < Special.MAX && ++s.extra[i] >= MahoragaConfig.hitsPerExtraStack) {
            s.extra[i] = 0;
            gain = true;
        }
        if (gain) Special.gain(p, s, i);
        Transformation.sync(p, s);
        return result;
    }
}
