package it.unibo;

import java.util.ArrayList;
import java.util.List;

import com.google.gwt.user.server.rpc.jakarta.RemoteServiceServlet;

import it.unibo.model.Annuncio;
import it.unibo.model.Esito;

/** Riceve le richieste del client sugli annunci e le passa ad AnnuncioManager. */
@SuppressWarnings("serial")
public class AnnuncioServiceImpl extends RemoteServiceServlet implements AnnuncioService {

	private final transient AnnuncioManager manager = new AnnuncioManager(new AnnuncioRepository());

	@Override
	public Esito pubblica(Annuncio annuncio) {
		try {
			manager.pubblica(utenteLoggato(), annuncio);
			return new Esito(true, "Annuncio pubblicato!");
		} catch (IllegalArgumentException e) {
			return new Esito(false, e.getMessage());
		}
	}

	@Override
	public Esito modifica(Annuncio annuncio) {
		try {
			manager.modifica(utenteLoggato(), annuncio);
			return new Esito(true, "Modifiche salvate!");
		} catch (IllegalArgumentException e) {
			return new Esito(false, e.getMessage());
		}
	}

	@Override
	public Esito rimuovi(String annuncioId) {
		try {
			manager.rimuovi(utenteLoggato(), annuncioId);
			return new Esito(true, "Annuncio eliminato.");
		} catch (IllegalArgumentException e) {
			return new Esito(false, e.getMessage());
		}
	}

	@Override
	public List<Annuncio> getMiei() {
		String username = utenteLoggato();
		return username == null ? new ArrayList<>() : manager.getMiei(username);
	}

	@Override
	public List<Annuncio> getAltri() {
		String username = utenteLoggato();
		return username == null ? new ArrayList<>() : manager.getAltri(username);
	}

	/** Lo username di chi ha fatto il login, preso dalla sessione e non dal client. */
	private String utenteLoggato() {
		return SessioneUtente.getUsername(getThreadLocalRequest());
	}
}
