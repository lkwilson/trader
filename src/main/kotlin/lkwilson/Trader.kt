package lkwilson

import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents

object Trader : ModInitializer {
  override fun onInitialize() {
    Config.load()
    // In singleplayer the game keeps running when the player switches worlds
    ServerLifecycleEvents.SERVER_STOPPED.register { LecternPlacers.clear() }
  }
}
