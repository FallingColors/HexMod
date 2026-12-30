package at.petrak.hexcasting.api.casting.eval.vm

import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation.NotDone
import net.minecraft.network.codec.ByteBufCodecs

/**
 * A continuation during the execution of a spell.
 */
sealed interface SpellContinuation : Iterable<NotDone> {
    object Done : SpellContinuation

    data class NotDone(val frame: ContinuationFrame, val next: SpellContinuation) : SpellContinuation

    fun pushFrame(frame: ContinuationFrame): SpellContinuation = NotDone(frame, this)

    companion object {
        @JvmStatic
        val CODEC = ContinuationFrame.Type.TYPED_CODEC.listOf().xmap(::fromList, ::toList)
        @JvmStatic
        val STREAM_CODEC = ContinuationFrame.Type.TYPED_STREAM_CODEC.apply(ByteBufCodecs.list()).map(::fromList, ::toList)

        private fun fromList(list: List<ContinuationFrame>): SpellContinuation {
            return list.foldRight(Done, ::NotDone)
        }

        private fun toList(sc: SpellContinuation): List<ContinuationFrame> {
            val result = ArrayList<ContinuationFrame>()
            for (node in sc) result.add(node.frame)
            return result
        }
    }

    class NotDoneIterator(cont: SpellContinuation) : Iterator<NotDone> {
        var node: SpellContinuation = cont

        override fun next(): NotDone {
            val cur = node
            if (cur is NotDone) {
                node = cur.next
                return cur
            }
            else throw NoSuchElementException()
        }

        override fun hasNext(): Boolean {
            return node is NotDone
        }
    }

    override fun iterator(): Iterator<NotDone> {
        return NotDoneIterator(this)
    }

    fun count(): Int {
        var size = 0
        for (node in this) size++
        return size
    }
}
