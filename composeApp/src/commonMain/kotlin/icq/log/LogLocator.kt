package icq.log

object LogLocator {
    private var tick: Long = 1L

    val logger: InMemoryAppLogger = InMemoryAppLogger(
        capacity = 200,
        clockMs = { tick++ },
    )
}
