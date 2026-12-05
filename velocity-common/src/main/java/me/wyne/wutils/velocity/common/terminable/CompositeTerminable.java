package me.wyne.wutils.velocity.common.terminable;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedDeque;

public final class CompositeTerminable implements Terminable, TerminableConsumer {

    private final Deque<AutoCloseable> closeables = new ConcurrentLinkedDeque<>();

    private CompositeTerminable() {}

    public static @NotNull CompositeTerminable create() {
        return new CompositeTerminable();
    }

    @Override
    public @NotNull <T extends AutoCloseable> T bind(@NotNull T terminable) {
        Objects.requireNonNull(terminable, "terminable");
        closeables.push(terminable);
        return terminable;
    }

    public void cleanup() {
        closeables.removeIf(ac -> ac instanceof Terminable t && t.isClosed());
    }

    @Override
    public void close() throws CompositeClosingException {
        List<Exception> exceptions = new ArrayList<>();
        AutoCloseable ac;
        while ((ac = closeables.poll()) != null) {
            try {
                ac.close();
            } catch (Exception e) {
                exceptions.add(e);
            }
        }
        if (!exceptions.isEmpty()) {
            throw new CompositeClosingException(exceptions);
        }
    }

    public void closeAndReport(@NotNull Logger logger) {
        try {
            close();
        } catch (CompositeClosingException e) {
            for (Exception cause : e.getCauses()) {
                logger.error("Exception while closing bound terminable", cause);
            }
        }
    }

}
