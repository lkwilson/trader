package lkwilson

import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.npc.villager.Villager
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.item.trading.MerchantOffers
import org.slf4j.LoggerFactory

object TradeNotifier {
  private val logger = LoggerFactory.getLogger("trader")

  /**
   * Tells whoever placed the villager's lectern which enchanted book it sells. If that isn't known,
   * such as when the lectern was placed before a restart, tells every nearby player instead.
   */
  fun notify(level: ServerLevel, villager: Villager) {
    val players = recipients(level, villager)
    // Reading the offers generates them, so leave them alone if there's nobody to tell
    if (players.isEmpty()) return

    val message = describe(villager.offers)
    logger.info(message.string)
    players.forEach { it.sendSystemMessage(message, !Config.messageWithChat) }
  }

  private fun recipients(level: ServerLevel, villager: Villager): List<ServerPlayer> {
    val lectern = villager.brain.getMemory(MemoryModuleType.JOB_SITE).orElse(null)
    val placer = lectern?.let { LecternPlacers.get(it) }
    if (placer != null) return listOfNotNull(level.server.playerList.getPlayer(placer))

    val maxDistanceSq = Config.notifyRadius * Config.notifyRadius
    return level.players().filter { it.distanceToSqr(villager) <= maxDistanceSq }
  }

  fun describe(offers: MerchantOffers): Component {
    for (offer in offers) {
      val enchantments = EnchantmentHelper.getEnchantmentsForCrafting(offer.result)
      val entry = enchantments.entrySet().firstOrNull() ?: continue
      val enchantment = entry.key.value()
      val cost = offer.baseCostA.count
      // The description is translatable, so each client shows it in its own language
      return Component.empty()
              .append(enchantment.description())
              .append(" ${entry.intValue}/${enchantment.maxLevel} @ $cost")
    }
    return Component.literal("None")
  }
}
