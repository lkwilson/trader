# trader

A server-side Minecraft mod that tells you which enchantment a Librarian just
received, so that you don't have to open the menu to check its trades.

When a villager takes a job at a lectern, whoever placed that lectern gets a
message such as `Mending 1/1 @ 12` (level, max level and emerald cost). If the
mod doesn't know who placed it, such as when it was placed before the last
server restart, every nearby player is told instead.

# Install

Published on Modrinth as `trader-lkwilson`. Put it in the server's `mods`
folder along with Fabric API and Fabric Language Kotlin. Players don't need to
install anything. It also works in singleplayer.

There are two jars:

- `mc1.21`: Minecraft 1.21.9 to 1.21.11
- `mc26`: Minecraft 26.1 to 26.4.1

Settings are in `config/trader.txt` and are read when the server starts:

- `modEnabled`: turn the mod on or off
- `messageWithChat`: `true` for chat, `false` for the overlay above the hotbar
- `notifyRadius`: how close, in blocks, a player must be to get the message when
  the lectern's placer isn't known

# Development

Needs a Java 25 JDK, either from nix or from `brew install openjdk@25`.

```
# Add the jdk to the current shell
nix develop

# Build both jars and run the in-game tests
./gradlew build

# Run the singleplayer test in a real client (needs a display, or xvfb-run)
./gradlew runClientGameTest

# Run a server, or a singleplayer client, to test the mod
./gradlew :mc26:runServer
./gradlew :mc26:runClient
```

The code in `src/` is shared. `mc1.21/` and `mc26/` hold what differs between
Minecraft versions.

# Release

Raise `mod_version` in `gradle.properties` and merge to `main`. CI builds, tests,
publishes to Modrinth and creates the GitHub release and its tag. Merges that
don't change the version don't release anything.

It needs a `MODRINTH_TOKEN` repository secret with the "Create versions" scope.
