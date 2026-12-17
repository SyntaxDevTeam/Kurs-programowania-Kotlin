package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerTeleportEvent
import java.util.UUID

private data class Punkt(
    val worldId: UUID,
    val x: Int,
    val y: Int,
    val z: Int,
    val yaw: Float,
    val pitch: Float
)

class Podroze(private val plugin: Powitanie) {
    private val domy = mutableMapOf<UUID, Punkt>()
    private val warpy = mutableMapOf<String, Punkt>()
    private val nazwaWarpa = Regex("[a-z0-9_-]{1,24}")

    private val podloze = setOf(
        Material.STONE,
        Material.COBBLESTONE,
        Material.GRASS_BLOCK,
        Material.DIRT,
        Material.OAK_PLANKS
    )

    fun pokazPozycje(player: Player) {
        val l = player.location
        player.sendMessage(
            plugin.message("position", mapOf(
                "world" to player.world.name,
                "x" to l.blockX.toString(),
                "y" to l.blockY.toString(),
                "z" to l.blockZ.toString()
            ))
        )
    }

    fun pokazBlok(player: Player) {
        val l = player.location
        val world = player.world
        val y = l.blockY - 1
        if (y !in world.minHeight until world.maxHeight ||
            !world.isChunkLoaded(Math.floorDiv(l.blockX, 16), Math.floorDiv(l.blockZ, 16))
        ) {
            player.sendMessage(plugin.message("block-unavailable"))
            return
        }

        val block = world.getBlockAt(l.blockX, y, l.blockZ)
        player.sendMessage(
            plugin.message("block-below", mapOf("material" to block.type.name))
        )
    }

    private fun punkt(location: Location): Punkt {
        return Punkt(
            checkNotNull(location.world).uid,
            location.blockX,
            location.blockY,
            location.blockZ,
            location.yaw,
            location.pitch
        )
    }

    private fun bezpiecznyCel(p: Punkt): Location? {
        val world = Bukkit.getWorld(p.worldId) ?: return null

        if (p.y <= world.minHeight || p.y >= world.maxHeight - 1) return null

        val chunkX = Math.floorDiv(p.x, 16)
        val chunkZ = Math.floorDiv(p.z, 16)
        if (!world.isChunkLoaded(chunkX, chunkZ)) return null

        val cel = Location(
            world, p.x + 0.5, p.y.toDouble(), p.z + 0.5, p.yaw, p.pitch
        )
        val border = world.worldBorder
        if (!border.isInside(cel.clone().add(-0.49, 0.0, -0.49)) ||
            !border.isInside(cel.clone().add(0.49, 0.0, 0.49))
        ) return null

        val dol = world.getBlockAt(p.x, p.y - 1, p.z)
        val nogi = world.getBlockAt(p.x, p.y, p.z)
        val glowa = world.getBlockAt(p.x, p.y + 1, p.z)

        if (dol.type !in podloze) return null
        if (!nogi.type.isAir || !glowa.type.isAir) return null

        return cel
    }

    private fun teleportuj(player: Player, p: Punkt) {
        val cel = bezpiecznyCel(p)
        if (cel == null) {
            player.sendMessage(plugin.message("travel-unsafe"))
            return
        }
        val ok = player.teleport(cel, PlayerTeleportEvent.TeleportCause.PLUGIN)
        val key = if (ok) "travel-success" else "travel-failed"
        player.sendMessage(plugin.message(key))
    }

    fun spawn(player: Player) {
        teleportuj(player, punkt(player.world.spawnLocation))
    }

    fun ustawDom(player: Player) {
        val p = punkt(player.location)
        if (bezpiecznyCel(p) == null) {
            player.sendMessage(plugin.message("travel-unsafe"))
            return
        }
        domy[player.uniqueId] = p
        player.sendMessage(plugin.message("home-saved"))
    }

    fun dom(player: Player) {
        val p = domy[player.uniqueId]
        if (p == null) {
            player.sendMessage(plugin.message("home-missing"))
            return
        }
        teleportuj(player, p)
    }

    fun ustawWarp(player: Player, rawName: String) {
        val name = rawName.lowercase()
        if (!nazwaWarpa.matches(name)) {
            player.sendMessage(plugin.message("warp-invalid"))
            return
        }
        val p = punkt(player.location)
        if (bezpiecznyCel(p) == null) {
            player.sendMessage(plugin.message("travel-unsafe"))
            return
        }
        warpy[name] = p
        player.sendMessage(plugin.message("warp-saved", mapOf("name" to name)))
    }

    fun warp(player: Player, rawName: String) {
        val name = rawName.lowercase()
        if (!nazwaWarpa.matches(name)) {
            player.sendMessage(plugin.message("warp-invalid"))
            return
        }
        val p = warpy[name]
        if (p == null) {
            player.sendMessage(plugin.message("warp-missing", mapOf("name" to name)))
            return
        }
        teleportuj(player, p)
    }

    fun podpowiedziWarpow(prefix: String): List<String> {
        return warpy.keys
            .filter { it.startsWith(prefix, ignoreCase = true) }
            .sorted()
    }
}
