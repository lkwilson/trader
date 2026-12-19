package lkwilson.test

import io.netty.channel.Channel
import io.netty.channel.embedded.EmbeddedChannel
import net.fabricmc.fabric.api.gametest.v1.GameTest
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.Connection
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.npc.villager.Villager
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks

class TraderGameTest {
  /** One test, since players from tests running side by side would be in range of each other. */
  @GameTest(maxTicks = 2400)
  fun tellsPlacerOrElseEveryoneNearby(helper: GameTestHelper) {
    for (x in 0..7) for (z in 0..7) helper.setBlock(x, 0, z, Blocks.STONE)
    val placer = player(helper)
    val bystander = player(helper)
    val lectern = BlockPos(4, 1, 4)
    val placerMessages = mutableListOf<String>()
    val bystanderMessages = mutableListOf<String>()
    helper.onEachTick {
      placerMessages += trades(placer)
      bystanderMessages += trades(bystander)
    }
    lateinit var villager: Villager

    helper.startSequence()
            .thenExecute {
              helper.placeAt(placer, ItemStack(Items.LECTERN), lectern.below(), Direction.UP)
              helper.check(
                      helper.getBlockState(lectern).block == Blocks.LECTERN,
                      "lectern was not placed"
              )
              villager = spawnVillager(helper)
            }
            .thenWaitUntil { helper.check(placerMessages.size == 1, "placer not told: ${describe(villager)}") }
            .thenIdle(20)
            .thenExecute {
              println("trader-test placer got: $placerMessages")
              helper.check(bystanderMessages.isEmpty(), "bystander was told")
              helper.check(placerMessages.size == 1, "placer told more than once")
              villager.discard()
              helper.setBlock(lectern, Blocks.AIR)
              // Not placed by a player, so nobody is on record for it
              helper.setBlock(BlockPos(6, 1, 6), Blocks.LECTERN)
              spawnVillager(helper)
            }
            .thenWaitUntil {
              helper.check(
                      placerMessages.size == 2 && bystanderMessages.size == 1,
                      "nearby players not told"
              )
            }
            .thenExecute { println("trader-test bystander got: $bystanderMessages") }
            .thenSucceed()
  }

  // The overload taking a plain string doesn't exist before 1.21.11
  private fun GameTestHelper.check(condition: Boolean, message: String) =
          assertTrue(condition, Component.literal(message))

  /** What a villager is up to, to explain a message that never came. */
  private fun describe(villager: Villager): String {
    val brain = villager.brain
    return "pos=${villager.position()} ticks=${villager.tickCount} removed=${villager.removalReason}" +
            " profession=${villager.villagerData.profession().unwrapKey().get()}" +
            " activity=${brain.activeNonCoreActivity}" +
            " jobSite=${brain.getMemory(MemoryModuleType.JOB_SITE)}" +
            " potentialJobSite=${brain.getMemory(MemoryModuleType.POTENTIAL_JOB_SITE)}"
  }

  private fun spawnVillager(helper: GameTestHelper): Villager {
    // By name because the constant's class differs between Minecraft versions
    val type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("villager"))
    return helper.spawn(type, BlockPos(2, 1, 2)) as Villager
  }

  private fun player(helper: GameTestHelper): ServerPlayer {
    val player = helper.makeMockServerPlayerInLevel()
    val pos = helper.absolutePos(BlockPos(1, 1, 6))
    player.setPos(pos.x + 0.5, pos.y.toDouble(), pos.z + 0.5)
    return player
  }

  /** Takes the trade messages sent to a mock player since the last call. */
  private fun trades(player: ServerPlayer): List<String> {
    // Found by type because field names differ between development and release jars
    val connection = fieldOfType(player.connection, Connection::class.java)
    val channel = fieldOfType(connection, Channel::class.java) as EmbeddedChannel
    val packets = generateSequence { channel.readOutbound<Any>() }.toList()
    return packets.filterIsInstance<ClientboundSystemChatPacket>().map { it.content().string }
            .filter { it == "None" || it.contains(" @ ") }
  }

  private fun <T> fieldOfType(owner: Any, type: Class<T>): T =
          generateSequence<Class<*>>(owner.javaClass) { it.superclass }
                  .flatMap { it.declaredFields.asSequence() }
                  .first { it.type == type }
                  .let {
                    it.isAccessible = true
                    type.cast(it.get(owner))
                  }
}
