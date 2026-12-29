package it.unibo;

import com.google.gwt.user.server.rpc.jakarta.RemoteServiceServlet;

import it.unibo.model.Esito;
import it.unibo.model.Utente;

/** Riceve le richieste del client sugli utenti e le passa a UtenteManager. */
@SuppressWarnings("serial")
public class UtenteServiceImpl extends RemoteServiceServlet implements UtenteService {

	private final transient UtenteManager manager =
			new UtenteManager(new UtenteRepository(), new PasswordHasher());

	@Override
	public Esito registra(String username, String nome, String password) {
		try {
			manager.registra(username, nome, password);
			return new Esito(true, "Registrazione completata!");
		} catch (IllegalArgumentException e) {
			return new Esito(false, e.getMessage());
		}
	}

	@Override
	public Utente login(String username, String password) {
		Utente utente = manager.login(username, password);
		if (utente != null) {
			SessioneUtente.apri(getThreadLocalRequest(), utente.getUsername());
		}
		return utente;
	}

	@Override
	public Utente getUtenteCorrente() {
		return manager.getProfilo(SessioneUtente.getUsername(getThreadLocalRequest()));
	}

	@Override
	public void logout() {
		SessioneUtente.chiudi(getThreadLocalRequest());
	}
}
