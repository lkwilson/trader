package lkwilson.mixin

import lkwilson.LecternPlacers
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.LecternBlock
import net.minecraft.world.level.block.state.BlockState
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(Block::class)
abstract class BlockMixin {
  @Inject(method = ["setPlacedBy"], at = arrayOf(At("HEAD")))
  private fun onPlacedBy(
          level: Level,
          pos: BlockPos,
          state: BlockState,
          placer: LivingEntity?,
          stack: ItemStack,
          info: CallbackInfo
  ) {
    if (state.block !is LecternBlock || level !is ServerLevel || placer !is ServerPlayer) return
    LecternPlacers.placed(GlobalPos.of(level.dimension(), pos.immutable()), placer.uuid)
  }
}
