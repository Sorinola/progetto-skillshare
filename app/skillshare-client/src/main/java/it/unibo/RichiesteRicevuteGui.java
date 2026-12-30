package it.unibo;

import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.RichiestaScambio;
import it.unibo.model.StatoRichiesta;
import it.unibo.model.Utente;

/** La pagina con le richieste di scambio ricevute dall'utente. */
public class RichiesteRicevuteGui {

	private final ScambioServiceAsync scambioService = GWT.create(ScambioService.class);

	private final Utente utente;
	private final FlexTable tabella = new FlexTable();
	private final Label messaggioLabel = new Label("Caricamento...");

	public RichiesteRicevuteGui(Utente utente) {
		this.utente = utente;
	}

	public void mostra() {
		RootPanel.get().clear();

		VerticalPanel mainPanel = new VerticalPanel();
		mainPanel.setSpacing(10);
		mainPanel.setWidth("100%");
		mainPanel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);

		Button homeButton = new Button("Torna alla home");

		mainPanel.add(new HTML("<h1>Richieste ricevute</h1>"));
		mainPanel.add(messaggioLabel);
		mainPanel.add(tabella);
		mainPanel.add(homeButton);
		RootPanel.get().add(mainPanel);

		tabella.setCellPadding(8);
		homeButton.addClickHandler(event -> new HomeGui(utente).mostra());
		carica();
	}

	private void carica() {
		scambioService.getRicevute(new AsyncCallback<List<RichiestaScambio>>() {
			@Override
			public void onSuccess(List<RichiestaScambio> richieste) {
				messaggioLabel.setText(richieste.isEmpty() ? "Non hai ancora ricevuto richieste." : "");
				riempiTabella(richieste);
			}

			@Override
			public void onFailure(Throwable errore) {
				messaggioLabel.setText("Errore di collegamento con il server. Riprova.");
			}
		});
	}

	private void riempiTabella(List<RichiestaScambio> richieste) {
		if (richieste.isEmpty()) {
			return;
		}
		tabella.setText(0, 0, "Da");
		tabella.setText(0, 1, "Cosa offre");
		tabella.setText(0, 2, "Stato");
		int riga = 1;
		for (RichiestaScambio richiesta : richieste) {
			tabella.setText(riga, 0, richiesta.getRichiedenteUsername());
			tabella.setText(riga, 1, richiesta.getProposta());
			tabella.setText(riga, 2, descrivi(richiesta.getStato()));
			riga++;
		}
	}

	private String descrivi(StatoRichiesta stato) {
		switch (stato) {
			case IN_ATTESA: return "In attesa";
			case ACCETTATA: return "Accettata";
			case RIFIUTATA: return "Rifiutata";
			default: return "Completata";
		}
	}
}
