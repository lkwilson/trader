package lkwilson

import java.util.UUID
import net.minecraft.core.GlobalPos

/** Who placed each lectern. Kept in memory only, so it starts empty each time a world is loaded. */
object LecternPlacers {
  private val placers = mutableMapOf<GlobalPos, UUID>()

  fun placed(pos: GlobalPos, player: UUID) {
    placers[pos] = player
  }

  fun clear() = placers.clear()

  fun get(pos: GlobalPos): UUID? = placers[pos]
}
