package lkwilson.mixin

import lkwilson.Config
import lkwilson.TradeNotifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.npc.villager.Villager
import net.minecraft.world.entity.npc.villager.VillagerProfession
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.Unique
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(Villager::class)
abstract class VillagerMixin {
  // Null until the first tick, so villagers loaded as librarians aren't announced
  @Unique private var traderLastProfession: ResourceKey<VillagerProfession>? = null

  @Inject(method = ["tick"], at = arrayOf(At("HEAD")))
  private fun onTick(info: CallbackInfo) {
    if (!Config.modEnabled) return
    val villager = this as Villager
    // Also skips the client's copy of the villager in singleplayer
    val level = villager.level() as? ServerLevel ?: return

    val profession = villager.villagerData.profession().unwrapKey().get()
    val last = traderLastProfession
    traderLastProfession = profession
    if (last == VillagerProfession.NONE && profession == VillagerProfession.LIBRARIAN) {
      TradeNotifier.notify(level, villager)
    }
  }
}
