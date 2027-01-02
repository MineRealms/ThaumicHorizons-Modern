package fr.wind_blade.isorropia.common.wand;

import dev.tc4port.thaumcraft.api.vis.VisChangePlan;
import dev.tc4port.thaumcraft.api.wand.WandApi;
import dev.tc4port.thaumcraft.api.wand.WandMaterialId;
import dev.tc4port.thaumcraft.api.wand.pipeline.WandContinuation;
import dev.tc4port.thaumcraft.api.wand.pipeline.WandPipelineApi;
import dev.tc4port.thaumcraft.api.wand.pipeline.WandPipelineHandler;
import dev.tc4port.thaumcraft.api.wand.pipeline.WandVisStages;
import fr.wind_blade.isorropia.Isorropia;
import net.minecraft.world.item.ItemStack;

/** The rift supplies the initial charge. The crystal rod's data pack binding prevents later refills. */
public final class CrystalWandParts {
    public static final WandMaterialId ROD = WandMaterialId.of(Isorropia.id("crystal"));
    public static final WandMaterialId CAP = WandMaterialId.of(Isorropia.id("crystal"));

    private CrystalWandParts() {
    }

    public static void register() {
        WandPipelineApi.define(Isorropia.id("disposable"), WandVisStages.CHANGE, new Disposable());
    }

    private static final class Disposable implements WandPipelineHandler<WandVisStages.Change, VisChangePlan> {
        // A plain simulated debit cannot refill the wand. Omit @Override to compile against TC4R 20820,
        // whose WandPipelineHandler predates this opt-in.
        public boolean allowsPlainPaymentSimulation() {
            return true;
        }

        @Override
        public VisChangePlan handle(WandVisStages.Change change,
                WandContinuation<WandVisStages.Change, VisChangePlan> next) {
            // Reject mixed transfers as a whole, before anything can settle against the source.
            if (addsVis(change.request().deltasCentivis().values())) return VisChangePlan.none();

            // Allow spending and extraction, unless another handler turns them into a refill.
            var plan = next.proceed(change);
            return addsVis(plan.deltasCentivis().values()) ? VisChangePlan.none() : plan;
        }
    }

    private static boolean addsVis(Iterable<Integer> deltas) {
        for (int delta : deltas) {
            if (delta > 0) return true;
        }
        return false;
    }

    public static ItemStack chargedWand() {
        return WandApi.createFullyCharged(ROD, CAP);
    }
}
