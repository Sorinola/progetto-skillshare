package it.unibo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Ricorda sul server chi ha fatto il login, usando la sessione HTTP.
 * Gli altri servizi la usano così: SessioneUtente.getUsername(getThreadLocalRequest()).
 */
public final class SessioneUtente {

	private static final String CHIAVE = "username";

	private SessioneUtente() {
	}

	/** Apre una sessione nuova per l'utente. */
	public static void apri(HttpServletRequest request, String username) {
		chiudi(request);
		request.getSession(true).setAttribute(CHIAVE, username);
	}

	/** Restituisce lo username di chi è loggato, oppure null se nessuno ha fatto il login. */
	public static String getUsername(HttpServletRequest request) {
		HttpSession sessione = request.getSession(false);
		return sessione == null ? null : (String) sessione.getAttribute(CHIAVE);
	}

	/** Chiude la sessione, se c'è. */
	public static void chiudi(HttpServletRequest request) {
		HttpSession sessione = request.getSession(false);
		if (sessione != null) {
			sessione.invalidate();
		}
	}
}
