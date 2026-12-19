package lkwilson.test

import java.util.concurrent.CopyOnWriteArrayList
import lkwilson.LecternPlacers
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.server.MinecraftServer
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks

/** Plays in singleplayer, where the client and server share one process. */
class SingleplayerTest : FabricClientGameTest {
  private val messages = CopyOnWriteArrayList<String>()

  override fun runTest(context: ClientGameTestContext) {
    ClientReceiveMessageEvents.GAME.register(
            ClientReceiveMessageEvents.Game { message, _ ->
              val text = message.string
              if (text == "None" || text.contains(" @ ")) messages += text
            }
    )

    val first = context.worldBuilder().create()
    val lectern: GlobalPos
    try {
      val server = first.server
      server.runCommand("item replace entity @p weapon.mainhand with minecraft:lectern")
      server.runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 45")
      context.waitFor { it.player?.mainHandItem?.`is`(Items.LECTERN) == true }
      context.waitTicks(20)
      context.input.pressKey { options -> options.keyUse }
      context.waitTicks(10)
      lectern = server.computeOnServer<GlobalPos, RuntimeException> { findLectern(it) }
      val placer = server.computeOnServer<Boolean, RuntimeException> {
        LecternPlacers.get(lectern) == it.playerList.players.single().uuid
      }
      check(placer) { "the player wasn't recorded as the placer" }
      expectOneMessage(context, server, "placed by hand")
    } finally {
      first.close()
    }

    check(LecternPlacers.get(lectern) == null) { "a placer carried over to the next world" }

    val second = context.worldBuilder().create()
    try {
      second.server.runCommand("execute at @p run setblock ~ ~ ~2 minecraft:lectern")
      expectOneMessage(context, second.server, "placed by a command")
    } finally {
      second.close()
    }
  }

  private fun expectOneMessage(
          context: ClientGameTestContext,
          server: TestServerContext,
          label: String
  ) {
    messages.clear()
    // Villagers only walk to a job site by day, and the clock is stopped at dawn in test worlds
    server.runCommand("time set day")
    server.runCommand("execute at @p run summon minecraft:villager ~2 ~ ~2")
    context.waitFor({ messages.isNotEmpty() }, 1200)
    // Leave time for a duplicate from the client's copy of the villager
    context.waitTicks(40)
    println("trader-test singleplayer, $label: $messages")
    check(messages.size == 1) { "expected one message, got $messages" }
    context.takeScreenshot("trader-" + label.replace(' ', '-'))
  }

  private fun findLectern(server: MinecraftServer): GlobalPos {
    val player = server.playerList.players.single()
    val level = player.level()
    val around = player.blockPosition()
    val pos =
            BlockPos.betweenClosed(around.offset(-5, -5, -5), around.offset(5, 5, 5))
                    .firstOrNull { level.getBlockState(it).block == Blocks.LECTERN }
                    ?: error("the lectern wasn't placed")
    return GlobalPos.of(level.dimension(), pos.immutable())
  }
}
