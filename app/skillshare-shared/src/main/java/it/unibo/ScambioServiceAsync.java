package it.unibo;

import java.util.List;

import com.google.gwt.user.client.rpc.AsyncCallback;

import it.unibo.model.Esito;
import it.unibo.model.RichiestaScambio;

/** Versione asincrona di ScambioService, usata dal client. */
public interface ScambioServiceAsync {

	void inviaRichiesta(String annuncioId, String proposta, AsyncCallback<Esito> callback);

	void getRicevute(AsyncCallback<List<RichiestaScambio>> callback);

	void getInviate(AsyncCallback<List<RichiestaScambio>> callback);

	void accetta(String richiestaId, AsyncCallback<Esito> callback);

	void rifiuta(String richiestaId, AsyncCallback<Esito> callback);
}
