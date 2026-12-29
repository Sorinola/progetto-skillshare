package it.unibo;

import com.google.gwt.user.server.rpc.jakarta.RemoteServiceServlet;

import it.unibo.model.Esito;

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
}
