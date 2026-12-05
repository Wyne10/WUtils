package me.wyne.wutils.velocity.common.terminable;

import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

public final class CompositeClosingException extends Exception {

    private final List<? extends Exception> causes;

    public CompositeClosingException(@NotNull List<? extends Exception> causes) {
        super("Exception(s) occurred whilst closing terminables: " + causes);
        this.causes = Collections.unmodifiableList(causes);
    }

    public @NotNull List<? extends Exception> getCauses() {
        return causes;
    }

}
