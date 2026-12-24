package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random

/** Una partita appena iniziata: posizione delle stanze, contenuto dei mobili e cifrario dipendono da [random]. */
internal fun newGame(rooms: List<RoomMap>, random: Random, agentKind: AgentKind, level: Int, extraSeconds: Int): GameState {
    val rules = Tuning.LEVELS[level - 1]
    val map = rooms.take(rooms.finalRoom + 1)
    val furniture = fillFurniture(map, random, rules.supplies)
    val places = placeRooms(map.size, random).let { if (map.last().isRun) it.withLastOnTheRight() else it }
    return GameState(
        places,
        Elevator(places.maxOf { it.floor }.toFloat()),
        roomIndex = 0,
        room = rooms[0].enteredFrom(places[0].entrance, agentKind, rules.robotPace),
        cipher = createCipher(random, rules.ringPositions, rules.linesPerRing),
        contents = furniture.contents,
        lamps = furniture.lamps,
        level = level,
        stepsLeft = (rules.gameSeconds + extraSeconds) * Game.STEPS_PER_SECOND,
        energy = rules.startEnergy,
        extraSeconds = extraSeconds,
        runSeed = random.nextInt(),
    )
}

/** Si apre solo la porta verso l'ascensore. */
internal fun RoomMap.enteredFrom(side: Side, agentKind: AgentKind, robotPace: Float) =
    Room(this, openSides = setOf(side), agent = agentAt(side, agentKind), calmSeconds = Tuning.ROBOT_CALM_SECONDS, robotPace = robotPace)
