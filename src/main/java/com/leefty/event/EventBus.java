package com.leefty.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import com.leefty.Leefty;

public final class EventBus {
	private static final int MAX_FAILURES = 3;
	private static final Map<Class<?>, List<Subscription<?>>> SUBSCRIPTIONS = new ConcurrentHashMap<>();

	private EventBus() {
	}

	/**
	 * Registriert einen Handler, der nur laeuft, solange {@code active} true liefert
	 * (bei Modulen: Modul eingeschaltet).
	 */
	public static <T extends Event> void subscribe(Class<T> type, BooleanSupplier active, Consumer<T> handler) {
		SUBSCRIPTIONS.computeIfAbsent(type, k -> new ArrayList<>()).add(new Subscription<>(active, handler));
	}

	@SuppressWarnings("unchecked")
	public static <T extends Event> T post(T event) {
		List<Subscription<?>> list = SUBSCRIPTIONS.get(event.getClass());
		if (list == null) {
			return event;
		}
		for (Subscription<?> raw : list) {
			Subscription<T> sub = (Subscription<T>) raw;
			if (sub.disabled || !sub.active.getAsBoolean()) {
				continue;
			}
			try {
				sub.handler.accept(event);
			} catch (Throwable t) {
				// Ein fehlerhaftes Modul soll nicht das ganze Spiel crashen.
				if (++sub.failures >= MAX_FAILURES) {
					sub.disabled = true;
					Leefty.LOGGER.error("Event-Handler fuer {} nach {} Fehlern deaktiviert", event.getClass().getSimpleName(), MAX_FAILURES, t);
				} else {
					Leefty.LOGGER.error("Fehler im Event-Handler fuer {}", event.getClass().getSimpleName(), t);
				}
			}
		}
		return event;
	}

	private static final class Subscription<T> {
		final BooleanSupplier active;
		final Consumer<T> handler;
		int failures;
		boolean disabled;

		Subscription(BooleanSupplier active, Consumer<T> handler) {
			this.active = active;
			this.handler = handler;
		}
	}
}
