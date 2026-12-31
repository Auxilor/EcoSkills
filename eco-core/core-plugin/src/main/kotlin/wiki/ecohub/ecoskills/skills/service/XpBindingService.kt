package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.counter.Counter

/** Binds each skill's XP gain methods, so the triggers they listen for give XP. */
class XpBindingService(private val accumulatorFor: (Skill) -> Accumulator) {
    @Volatile
    private var bound = emptyList<Counter>()

    /** Unbinds what was bound before, then binds [skills]' XP gain methods. */
    fun bind(skills: List<Skill>) {
        unbindAll()

        bound = skills.flatMap { skill ->
            val accumulator = accumulatorFor(skill)
            skill.progression.xpGainMethods.onEach { it.bind(accumulator) }
        }
    }

    fun unbindAll() {
        bound.forEach(Counter::unbind)
        bound = emptyList()
    }
}
