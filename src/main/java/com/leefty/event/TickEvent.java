package com.leefty.event;

/** Wird am Ende jedes Client-Ticks gesendet, solange Spieler und Welt existieren. */
public final class TickEvent implements Event {
	public static final TickEvent INSTANCE = new TickEvent();

	private TickEvent() {
	}
}
