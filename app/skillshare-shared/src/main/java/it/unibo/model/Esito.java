package it.unibo.model;

import java.io.Serializable;

/**
 * La risposta del server a un'operazione: riuscita oppure no, con un messaggio per l'utente.
 * Si usa al posto delle eccezioni, che GWT non riesce a mandare al client con Java 17.
 */
@SuppressWarnings("serial")
public class Esito implements Serializable {
	private boolean riuscito;
	private String messaggio;

	public Esito() {
	}

	public Esito(boolean riuscito, String messaggio) {
		this.riuscito = riuscito;
		this.messaggio = messaggio;
	}

	public boolean isRiuscito() { return riuscito; }

	public String getMessaggio() { return messaggio; }
}
