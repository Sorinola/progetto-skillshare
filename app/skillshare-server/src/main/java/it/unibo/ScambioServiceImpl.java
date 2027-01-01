package it.unibo;

import java.util.List;

import com.google.gwt.user.server.rpc.jakarta.RemoteServiceServlet;

import it.unibo.model.Esito;
import it.unibo.model.RichiestaScambio;

/** Riceve le richieste del client sugli scambi e le passa a ScambioManager. */
@SuppressWarnings("serial")
public class ScambioServiceImpl extends RemoteServiceServlet implements ScambioService {

	private final transient ScambioManager manager =
			new ScambioManager(new ScambioRepository(), new AnnuncioRepository());

	@Override
	public Esito inviaRichiesta(String annuncioId, String proposta) {
		try {
			manager.inviaRichiesta(utenteLoggato(), annuncioId, proposta);
			return new Esito(true, "Richiesta inviata!");
		} catch (IllegalArgumentException e) {
			return new Esito(false, e.getMessage());
		}
	}

	@Override
	public List<RichiestaScambio> getRicevute() {
		return manager.getRicevute(utenteLoggato());
	}

	@Override
	public List<RichiestaScambio> getInviate() {
		return manager.getInviate(utenteLoggato());
	}

	@Override
	public Esito accetta(String richiestaId) {
		try {
			manager.accetta(utenteLoggato(), richiestaId);
			return new Esito(true, "Richiesta accettata!");
		} catch (IllegalArgumentException e) {
			return new Esito(false, e.getMessage());
		}
	}

	@Override
	public Esito rifiuta(String richiestaId) {
		try {
			manager.rifiuta(utenteLoggato(), richiestaId);
			return new Esito(true, "Richiesta rifiutata.");
		} catch (IllegalArgumentException e) {
			return new Esito(false, e.getMessage());
		}
	}

	private String utenteLoggato() {
		return SessioneUtente.getUsername(getThreadLocalRequest());
	}
}
