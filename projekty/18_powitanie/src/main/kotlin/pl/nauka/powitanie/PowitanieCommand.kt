package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class PowitanieCommand : CommandExecutor, TabCompleter {

    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): Boolean {
        if (!sender.hasPermission("powitanie.uzyj")) {
            sender.sendMessage("Nie masz uprawnienia do tej komendy.")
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
                    sender.sendMessage("Nie masz uprawnienia powitanie.witaj.")
                    return true
                }
                if (args.size != 2) return false
                przywitaj(sender, args[1])
                true
            }
            else -> false
        }
    }

    private fun pokazPomoc(sender: CommandSender, label: String) {
        sender.sendMessage("/$label pomoc - lista komend")
        if (sender is Player) {
            sender.sendMessage("/$label info - informacje o graczu")
        }
        if (sender.hasPermission("powitanie.witaj")) {
            sender.sendMessage("/$label witaj <nick> - przywitaj gracza")
        }
    }

    private fun pokazInfo(sender: CommandSender) {
        if (sender !is Player) {
            sender.sendMessage("Ta opcja jest dostepna tylko w grze.")
            return
        }

        sender.sendMessage("Nick: ${sender.name}")
        sender.sendMessage("UUID: ${sender.uniqueId}")
        sender.sendMessage("Swiat: ${sender.world.name}")
    }

    private fun przywitaj(sender: CommandSender, nick: String) {
        val cel = Bukkit.getPlayerExact(nick)

        if (cel == null || (sender is Player && !sender.canSee(cel))) {
            sender.sendMessage("Nie znaleziono gracza online.")
            return
        }

        cel.sendMessage("Witaj, ${cel.name}! Pozdrowienia od ${sender.name}.")
        sender.sendMessage("Wyslano powitanie do ${cel.name}.")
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
            if (sender is Player) opcje.add("info")
            if (sender.hasPermission("powitanie.witaj")) opcje.add("witaj")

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

        return emptyList()
    }
}
