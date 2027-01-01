package it.unibo;

import java.util.List;

import com.google.gwt.user.server.rpc.jakarta.RemoteServiceServlet;

import it.unibo.model.Esito;
import it.unibo.model.Messaggio;

/** Riceve le richieste del client sulla chat e le passa a ChatManager. */
@SuppressWarnings("serial")
public class ChatServiceImpl extends RemoteServiceServlet implements ChatService {

	private final transient ChatManager manager =
			new ChatManager(new MessaggioRepository(), new ScambioRepository());

	@Override
	public Esito inviaMessaggio(String richiestaId, String testo) {
		try {
			manager.inviaMessaggio(utenteLoggato(), richiestaId, testo);
			return new Esito(true, "");
		} catch (IllegalArgumentException e) {
			return new Esito(false, e.getMessage());
		}
	}

	@Override
	public List<Messaggio> getMessaggi(String richiestaId) {
		return manager.getMessaggi(utenteLoggato(), richiestaId);
	}

	private String utenteLoggato() {
		return SessioneUtente.getUsername(getThreadLocalRequest());
	}
}
