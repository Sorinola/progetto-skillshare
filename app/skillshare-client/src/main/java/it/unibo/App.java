package it.unibo;

import com.google.gwt.core.client.EntryPoint;
import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;

import it.unibo.model.Utente;

/**
 * Entry point classes define <code>onModuleLoad()</code>.
 */
public class App implements EntryPoint {

	/**
	 * Apre la home se l'utente è già loggato, altrimenti la pagina di login.
	 */
	public void onModuleLoad() {
		UtenteServiceAsync utenteService = GWT.create(UtenteService.class);
		utenteService.getUtenteCorrente(new AsyncCallback<Utente>() {
			@Override
			public void onSuccess(Utente utente) {
				if (utente == null) {
					new LoginGui().mostra();
				} else {
					new HomeGui(utente).mostra();
				}
			}

			@Override
			public void onFailure(Throwable errore) {
				new LoginGui().mostra();
			}
		});
	}
}
