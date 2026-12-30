package ch.njol.skript.events.wrapper.marker;

/**
 * Marker interface for {@link ch.njol.skript.events.wrapper.EventWrapper} subclasses whose
 * underlying Minestom event should be dispatched to Skript before instance-scoped listeners
 * (such as combat features attached to {@code instance.eventNode()}).
 */
public interface PreInstanceEventMarker {
}
