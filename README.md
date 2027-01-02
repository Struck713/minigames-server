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

`/map export` writes a `config.json` into the current world's folder. `data.json` is written by hand.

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
