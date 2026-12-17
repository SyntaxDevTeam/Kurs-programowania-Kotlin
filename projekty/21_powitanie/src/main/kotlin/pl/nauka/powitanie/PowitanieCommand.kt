package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class PowitanieCommand(
    private val plugin: Powitanie,
    private val menu: PowitanieMenu,
    private val podroze: Podroze
) : CommandExecutor, TabCompleter {

    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): Boolean {
        if (!sender.hasPermission("powitanie.uzyj")) {
            sender.sendMessage(plugin.message("no-permission"))
            return true
        }

        return when (args.firstOrNull()?.lowercase()) {
            null, "pomoc" -> {
                if (args.size > 1) return false
                pokazPomoc(sender, label)
                true
            }
            "info" -> {
                if (args.size != 1) return false
                pokazInfo(sender)
                true
            }
            "witaj" -> {
                if (!sender.hasPermission("powitanie.witaj")) {
                    sender.sendMessage(plugin.message("no-permission"))
                    return true
                }
                if (args.size != 2) return false
                przywitaj(sender, args[1])
                true
            }
            "menu" -> {
                if (args.size != 1) return false
                if (sender !is Player) {
                    sender.sendMessage(plugin.message("player-only"))
                    return true
                }
                menu.open(sender)
                true
            }
            "pozycja", "blok", "spawn", "ustawdom", "dom", "ustawwarp", "warp" -> {
                val opcja = args[0].lowercase()
                val wymagane = if (opcja == "ustawwarp" || opcja == "warp") 2 else 1
                if (args.size != wymagane) return false
                if (sender !is Player) {
                    sender.sendMessage(plugin.message("player-only"))
                    return true
                }
                if (opcja == "ustawwarp" && !sender.hasPermission("powitanie.ustawwarp")) {
                    sender.sendMessage(plugin.message("no-permission"))
                    return true
                }

                when (opcja) {
                    "pozycja" -> podroze.pokazPozycje(sender)
                    "blok" -> podroze.pokazBlok(sender)
                    "spawn" -> podroze.spawn(sender)
                    "ustawdom" -> podroze.ustawDom(sender)
                    "dom" -> podroze.dom(sender)
                    "ustawwarp" -> podroze.ustawWarp(sender, args[1])
                    "warp" -> podroze.warp(sender, args[1])
                }
                true
            }
            "reload" -> {
                if (!sender.hasPermission("powitanie.reload")) {
                    sender.sendMessage(plugin.message("reload-no-permission"))
                    return true
                }
                if (args.size != 1) return false
                plugin.reloadConfig()
                sender.sendMessage(plugin.message("reload-success"))
                true
            }
            else -> false
        }
    }

    private fun pokazPomoc(sender: CommandSender, label: String) {
        sender.sendMessage(plugin.message("help-header"))
        sender.sendMessage(plugin.message("help-base", mapOf("label" to label)))

        if (sender is Player) {
            sender.sendMessage(plugin.message("help-info", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-menu", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-position", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-block", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-spawn", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-sethome", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-home", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-warp", mapOf("label" to label)))
            if (sender.hasPermission("powitanie.ustawwarp")) {
                sender.sendMessage(plugin.message("help-setwarp", mapOf("label" to label)))
            }
        }
        if (sender.hasPermission("powitanie.witaj")) {
            sender.sendMessage(plugin.message("help-welcome", mapOf("label" to label)))
        }
        if (sender.hasPermission("powitanie.reload")) {
            sender.sendMessage(plugin.message("help-reload", mapOf("label" to label)))
        }
    }

    private fun pokazInfo(sender: CommandSender) {
        if (sender !is Player) {
            sender.sendMessage(plugin.message("player-only"))
            return
        }
        sender.sendMessage(plugin.message("info-name", mapOf("player" to sender.name)))
        sender.sendMessage(plugin.message("info-uuid", mapOf("uuid" to sender.uniqueId.toString())))
        sender.sendMessage(plugin.message("info-world", mapOf("world" to sender.world.name)))
    }

    private fun przywitaj(sender: CommandSender, nick: String) {
        val cel = Bukkit.getPlayerExact(nick)
        if (cel == null || (sender is Player && !sender.canSee(cel))) {
            sender.sendMessage(plugin.message("player-not-found"))
            return
        }
        cel.sendMessage(
            plugin.message("welcome-received", mapOf("player" to cel.name, "sender" to sender.name))
        )
        sender.sendMessage(plugin.message("welcome-sent", mapOf("player" to cel.name)))
    }

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        alias: String,
        args: Array<out String>
    ): List<String> {
        if (!sender.hasPermission("powitanie.uzyj")) return emptyList()
        if (args.size == 1) {
            val opcje = mutableListOf("pomoc")
            if (sender is Player) {
                opcje.add("info")
                opcje.add("menu")
                opcje.addAll(listOf("pozycja", "blok", "spawn", "ustawdom", "dom", "warp"))
                if (sender.hasPermission("powitanie.ustawwarp")) opcje.add("ustawwarp")
            }
            if (sender.hasPermission("powitanie.witaj")) opcje.add("witaj")
            if (sender.hasPermission("powitanie.reload")) opcje.add("reload")
            return opcje.filter { it.startsWith(args[0], ignoreCase = true) }
        }
        if (args.size == 2 &&
            args[0].equals("witaj", ignoreCase = true) &&
            sender.hasPermission("powitanie.witaj")
        ) {
            return Bukkit.getOnlinePlayers()
                .filter { sender !is Player || sender.canSee(it) }
                .map { it.name }
                .filter { it.startsWith(args[1], ignoreCase = true) }
                .sorted()
        }
        if (args.size == 2 && sender is Player &&
            args[0].equals("warp", ignoreCase = true)
        ) {
            return podroze.podpowiedziWarpow(args[1])
        }
        return emptyList()
    }
}
