# minigames-server

A Spigot 26.1.2 plugin for a minigame server: a hub, game lobbies with map voting, and TNT Tag, Zombie Survival, Hunger Games, Murder Mystery, Ice Ball and Block Hunt.

## Requirements

- Java 25
- [BuildTools](https://www.spigotmc.org/wiki/buildtools/), to make the Spigot jar
- PostgreSQL (`compose.yaml` runs one in Docker)
- The ProtocolLib plugin on the server
- Docker, to run the tests

## Build

Spigot is not published to a Maven repository, so build it once. This installs it into your local Maven repository, where Gradle looks for it:

```sh
java -jar BuildTools.jar --rev 26.1.2
```

Then:

```sh
./gradlew build
```

The plugin is `build/libs/StrucksMinigames-1.0-SNAPSHOT-all.jar`. Use the `-all` jar: it includes the database libraries.

To build straight into a server's `plugins` folder, set `pluginOutputDirectory` in `~/.gradle/gradle.properties`:

```properties
pluginOutputDirectory=/path/to/server/plugins
```

Use forward slashes on Windows too, for example `E:/Servers/minigames-server/plugins`.

## Server setup

1. Set up a Spigot 26.1.2 server with the jar BuildTools made.
2. Put ProtocolLib and the `-all` jar in `plugins/`.
3. Set up the database (below).
4. The hub is the world named `world`. The game lobby is a second world named `world_gamelobby`. The plugin loads the extra worlds listed in `worlds.json` in the server folder, and rewrites that file when it stops, so put the world's folder in place and create the file before the first start:

   ```json
   ["world_gamelobby"]
   ```

5. Add maps under `maps/` (below).

Players must accept the server resource pack set in `ServerConstants`, or they are kicked.

## Database

Start the bundled PostgreSQL, which listens on port 5433:

```sh
docker compose up -d
```

The first start of the server writes `plugins/Hub/config.yml`, which already matches `compose.yaml`:

```yaml
database:
  url: jdbc:postgresql://localhost:5433/minigames
  user: minigames
  password: minigames
```

Change it to use another database. The plugin creates and updates its tables itself, and disables itself if it cannot connect.

## Maps

Each map is a folder in the server directory:

```
maps/
  <game name>/
    <any folder name>/
      config.json   name, description and authors
      data.json     positions
      ...           the world save itself
```

`<game name>` is one of `TNT Tag`, `Zombie Survival`, `Hunger Games`, `Murder Mystery`, `Ice Ball` or `Block Hunt`. The plugin creates these folders when it starts. It copies a map's folder to make the world that a lobby plays in.

`config.json`:

```json
{
  "name": "Castle",
  "description": "A castle on a hill.",
  "authors": ["Alice", "Bob"]
}
```

`data.json` holds named lists of points:

```json
{
  "points": {
    "spawns": [
      { "x": 10.5, "y": 65, "z": -4.5, "yaw": 90, "pitch": 0 },
      { "x": -8.5, "y": 65, "z": 12.5 }
    ]
  }
}
```

`yaw` is the direction faced horizontally and `pitch` is the angle up or down, as on the F3 screen. Both are 0 if left out.

| Key | Used by | Meaning |
| --- | --- | --- |
| `points.spawns` | every game | Where players start. Give at least one per player. |
| `points.spawns` | Ice Ball | The first two points are opposite corners of the area players start in. |
| `points.zombie` | Zombie Survival | Where zombies appear. |
| `points.basic` | Hunger Games | Chests with basic loot. |
| `points.center` | Hunger Games | Chests with the better loot in the middle. |
| `disguises` | Block Hunt | Optional. Block names to hide as, next to `points`, not inside it. |

For example, a Block Hunt map:

```json
{
  "points": { "spawns": [{ "x": 0.5, "y": 65, "z": 0.5 }] },
  "disguises": ["BOOKSHELF", "BARREL", "HAY_BLOCK"]
}
```

`/map init <name>` starts a draft from the files already in the current world's folder, and `/map export` writes both files back there. Entries the command does not know, such as `disguises`, are added by hand and kept.

## Code layout

`com.noah.mg` is split by feature. `Hub` is the plugin: it creates everything and registers commands and listeners.

| Package | Holds |
| --- | --- |
| `game` | Lobbies, rounds and everything modes share, with `kit`, `map`, `menu`, `payout` and `cooldown`. |
| `game.mode` | One package per mode. Only that mode uses what is in it. |
| `hub` | The hub world: portals and characters, parkour, messages, builder worlds. |
| `player` | Online players, login, ranks and levels, with `friends`, `punish`, `log` and `statistics`. |
| `cosmetics` | Hats and crates. |
| `database` | All SQL, one repository per subject, and the thread it runs on. |
| `command`, `menu`, `scoreboard` | What commands, menus and scoreboards are built from. |
| `listeners` | Events handled for the hub and games together. |
| `util` | Helpers that know no feature, apart from taking a `SlimePlayer` where a `Player` would do. |

Where things go:

- A command, menu or listener lives with its feature. `command.general` is for commands that have none, and `command.test` for those behind `test-commands`.
- SQL stays in `database` although the rest is split by feature, because several repositories write the same `players` row.
- Something used once stays in the class that uses it. It gets its own class when it has a second user, holds state, or cannot be tested where it is, as most game classes need a running server to load.
- An interface needs two implementations. Tests replace a repository with a subclass.
- Database work runs on the one thread of `DatabaseExecutor`, which keeps reads behind the writes before them. Only log entries do not: a timer writes them in batches and retries those that fail.
- Once the server is running, a manager that reads from the database returns a `Pending`. Call `then` on it to get the result, or the failure, back on the main thread. Its `now` only works inside a database task.
- A class that combines what several managers read in one task, such as `/profile`, is given the `DatabaseExecutor` in its constructor. Managers do not hand it out.

To add a mode, extend `Game` in a new `game.mode` package, then add it to `GameItems`, give it a lobby in `GameManager` and a place in the selector in `GameInventory`.

## Tests

```sh
./gradlew test
```

The repository and importer tests start PostgreSQL and MongoDB containers with Testcontainers, so Docker must be running.

## Importing from MongoDB

A one-off importer copies the data of the old MongoDB store into PostgreSQL. `--zone` is the time zone the old server ran in. Try it with `--dry-run` first, which rolls everything back and prints the report:

```sh
./gradlew importMongo -PimportArgs="--zone Europe/London --dry-run"
```

Other options are `--mongo-url`, `--mongo-db`, `--pg-url`, `--pg-user` and `--pg-password`. The defaults are a local MongoDB with a database named `database`, and the PostgreSQL from `compose.yaml`.
