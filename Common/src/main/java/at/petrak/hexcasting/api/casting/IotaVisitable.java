package at.petrak.hexcasting.api.casting;

import at.petrak.hexcasting.api.casting.iota.ContinuationIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import it.unimi.dsi.fastutil.ints.IntIntMutablePair;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.UnaryOperator;

public interface IotaVisitable<T extends IotaVisitable<T>> {
    /**
     * This method is called to determine whether the iota is above the max serialisation depth/serialisation count
     * limits. It should return every "iota" that is a subelement of this iota.
     * For example, if you implemented a Map&lt;Iota, Iota&gt;, then it should be an iterable over the keys *and*
     * values of the map. If you implemented a typed List&lt;Double&gt; iota for some reason, you should instead override
     * {@link Iota#size}.
     */
    default @NotNull Iterable<Iota> subIotas() {
        return List.of();
    }

    /**
     * Applies the given operator to all iotas in this iota's tree (recursive subIotas).
     * @param visitor Applied to this iota then every element of the resulting iota's tree.
     * @return The IotaVisitable after all subiotas have been visited (and potentially replaced).
     */
    default T visit(UnaryOperator<Iota> visitor) {
        return visitChildren(visitor);
    }

    /**
     * Applies the given operator to all iotas in this iota's tree, **excluding** this iota. This must be called on an
     * iota just before it is returned from {@link Iota#visit}. You should try to preserve your iota's identity if
     * the operator doesn't modify anything.
     */
    @SuppressWarnings("unchecked")
    default T visitChildren(UnaryOperator<Iota> visitor) {
        return (T) this;
    }

    /**
     * This method is called to determine whether the IotaVisitable is above the max serialisation depth/serialisation count limits.
     * This is an alternative to deriving subIotas for if your IotaVisitable is a datastructure of variable size over something that
     * doesn't make sense to convert to an Iota iterable, such as {@link ContinuationIota}, or a typed List&lt;Double&gt;.
     * It should return "1" per "iota sized" unit of memory that it would occupy. Easy option, return the element count of
     * your data structure.
     */
    int size();

    default int depth() {
        return 1;
    }

    /**
     * This method calculates values of {@link IotaVisitable#size()} and {@link IotaVisitable#depth()} from {@link IotaVisitable#subIotas()}.<p>
     * Results are supplied to {@linkplain IntConsumer} arguments, useful for passing private field setters.
     * @param size cached size setter.
     * @param depth cached depth setter.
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

    /**
     * {@link IotaVisitable#recalcSize(IntConsumer, IntConsumer)} with results packed into a pair of integers.
     * @return {@code Pair.of(size, depth)}.
     */
    default IntIntMutablePair recalcSize() {
        var result = new IntIntMutablePair(-1, -1);
        recalcSize(result::left, result::right);
        return result;
    }
}
