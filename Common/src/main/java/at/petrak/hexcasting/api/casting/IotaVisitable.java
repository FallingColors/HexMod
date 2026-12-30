package at.petrak.hexcasting.api.casting;

import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame;
import at.petrak.hexcasting.api.casting.iota.ContinuationIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.UnaryOperator;

/**
 * Interface generalizing iota tree traversal.<p>
 * Used for types holding a tree of other iotas, such as {@linkplain ListIota}, {@linkplain ContinuationIota} and {@linkplain ContinuationFrame}.
 * @param <T> should be set to implementing class, determines return type for visit and visitChildren.
 */
public interface IotaVisitable<T extends IotaVisitable<T>> {
    /**
     * This method is called to determine whether the iota is above the max serialisation depth/serialisation count limits.
     * It should return every "iota" that is a subelement of this.<p>
     * For example, if you implemented a Map&lt;Iota, Iota&gt;, then it should be an iterable over the keys <i>and</i>
     * values of the map. If you implemented a typed List&lt;Double&gt; iota for some reason, you should instead override
     * {@link Iota#size}.
     */
    default @NotNull Iterable<Iota> subIotas() {
        return List.of();
    }

    /**
     * Applies the given operator to all iotas in this iota's tree (recursive subIotas).
     * @param visitor Applied to this iota then every element of the resulting iota's tree.
     * @return The {@linkplain IotaVisitable} after all subiotas have been visited (and potentially replaced).
     */
    default T visit(UnaryOperator<Iota> visitor) {
        return visitChildren(visitor);
    }

    /**
     * Applies the given operator to all iotas in this iota's tree, <b>excluding</b> this iota.<p>
     * This must be called on an iota just before it is returned from {@link Iota#visit}.
     * <p> You should try to preserve your iota's identity if the operator doesn't modify anything.
     */
    @SuppressWarnings("unchecked")
    default T visitChildren(UnaryOperator<Iota> visitor) {
        return (T) this;
    }

    /**
     * This method is called to determine whether this is above the max serialisation <b>count</b> limits.<p>
     * It should return {@code 1} per "iota sized" unit of memory that it, and it's subIotas would occupy.<p>
     * If your {@linkplain IotaVisitable} is a datastructure of something that doesn't make sense to convert to an Iota iterable,
     * such as a {@linkplain List}{@linkplain Double &lt;Double&gt;}, simple option would be the element count of your data structure.
     */
    int size();

    /**
     * This method is called to determine whether this is above the max serialisation <b>depth</b> limits.
     * @return maximum depth between all subIotas plus 1
     */
    default int depth() {
        return 1;
    }

    /**
     * This method calculates values of {@link IotaVisitable#size()} and {@link IotaVisitable#depth()} from {@link IotaVisitable#subIotas()}.<p>
     * Results are supplied to {@linkplain IntConsumer} arguments, useful for passing private field setters.
     * @param size size setter.
     * @param depth depth setter.
     */
    default void recalcSize(IntConsumer size, IntConsumer depth) {
        var totalSize = 1;
        var maxChildDepth = 0;
        for (Iota iota : this.subIotas()) {
            totalSize += iota.size();
            maxChildDepth = Math.max(maxChildDepth, iota.depth());
        }
        size.accept(totalSize);
        depth.accept(maxChildDepth + 1);
    }
}
