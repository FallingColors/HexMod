package at.petrak.hexcasting.api.casting.iota;

import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * Logic and data bundle to reduce code replication for collection-like iotas.
 */
public abstract class CollectionIota extends Iota {
    private int size;
    private int depth;

    protected CollectionIota(@NotNull Supplier<IotaType<? extends Iota>> type) {
        super(type);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int depth() {
        return depth;
    }

    protected void initSize() {
        recalcSize(size -> this.size = size, depth -> this.depth = depth);
    }
}
