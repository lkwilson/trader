package lkwilson

import net.fabricmc.api.ModInitializer

object Trader : ModInitializer {
  override fun onInitialize() {
    Config.load()
  }
}
