package net.nicolas.calcium.entity;

import net.nicolas.calcium.core.util.ViewfinderViews;
import org.jspecify.annotations.Nullable;

public interface ViewfinderViewer {

    ViewfinderViews.@Nullable View calcium$getView();

    void calcium$setView(ViewfinderViews.@Nullable View view);

}