package it.unibo;

import java.util.List;

import com.google.gwt.user.client.rpc.AsyncCallback;

import it.unibo.model.Annuncio;
import it.unibo.model.Esito;

/** Versione asincrona di AnnuncioService, usata dal client. */
public interface AnnuncioServiceAsync {

	void pubblica(Annuncio annuncio, AsyncCallback<Esito> callback);

	void modifica(Annuncio annuncio, AsyncCallback<Esito> callback);

	void rimuovi(String annuncioId, AsyncCallback<Esito> callback);

	void getMiei(AsyncCallback<List<Annuncio>> callback);

	void getAltri(AsyncCallback<List<Annuncio>> callback);
}
