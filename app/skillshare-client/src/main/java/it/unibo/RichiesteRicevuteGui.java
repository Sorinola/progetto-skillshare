package it.unibo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.Annuncio;
import it.unibo.model.Esito;
import it.unibo.model.RichiestaScambio;
import it.unibo.model.StatoRichiesta;
import it.unibo.model.Utente;

/** La pagina con le richieste di scambio ricevute dall'utente, che può accettarle o rifiutarle. */
public class RichiesteRicevuteGui {

	private final ScambioServiceAsync scambioService = GWT.create(ScambioService.class);
	private final AnnuncioServiceAsync annuncioService = GWT.create(AnnuncioService.class);

	private final Utente utente;
	private final FlexTable tabella = new FlexTable();
	private final Label messaggioLabel = new Label("Caricamento...");

	/** Per ogni id di annuncio, il suo titolo: le richieste contengono solo l'id. */
	private final Map<String, String> titoli = new HashMap<>();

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
		caricaTitoli();
	}

	/** Prima carica i titoli degli annunci, poi le richieste. */
	private void caricaTitoli() {
		annuncioService.getMiei(new AsyncCallback<List<Annuncio>>() {
			@Override
			public void onSuccess(List<Annuncio> annunci) {
				for (Annuncio annuncio : annunci) {
					titoli.put(annuncio.getId(), annuncio.getTitolo());
				}
				carica("");
			}

			@Override
			public void onFailure(Throwable errore) {
				messaggioLabel.setText("Errore di collegamento con il server. Riprova.");
			}
		});
	}

	/** Carica le richieste e, quando sono arrivate, mostra il messaggio. */
	private void carica(String messaggio) {
		scambioService.getRicevute(new AsyncCallback<List<RichiestaScambio>>() {
			@Override
			public void onSuccess(List<RichiestaScambio> richieste) {
				messaggioLabel.setText(richieste.isEmpty() ? "Non hai ancora ricevuto richieste." : messaggio);
				riempiTabella(richieste);
			}

			@Override
			public void onFailure(Throwable errore) {
				messaggioLabel.setText("Errore di collegamento con il server. Riprova.");
			}
		});
	}

	private void riempiTabella(List<RichiestaScambio> richieste) {
		tabella.removeAllRows();
		if (richieste.isEmpty()) {
			return;
		}
		tabella.setText(0, 0, "Annuncio");
		tabella.setText(0, 1, "Da");
		tabella.setText(0, 2, "Cosa offre");
		tabella.setText(0, 3, "Stato");
		int riga = 1;
		for (RichiestaScambio richiesta : richieste) {
			String titolo = titoli.get(richiesta.getAnnuncioId());
			tabella.setText(riga, 0, titolo == null ? "(annuncio eliminato)" : titolo);
			tabella.setText(riga, 1, richiesta.getRichiedenteUsername());
			tabella.setText(riga, 2, richiesta.getProposta());
			tabella.setText(riga, 3, descrivi(richiesta.getStato()));
			if (richiesta.getStato() == StatoRichiesta.IN_ATTESA) {
				tabella.setWidget(riga, 4, creaPulsanti(richiesta));
			}
			if (richiesta.getStato() == StatoRichiesta.ACCETTATA) {
				tabella.setWidget(riga, 4, creaChatButton(richiesta));
			}
			riga++;
		}
	}

	/** I pulsanti per rispondere a una richiesta in attesa. */
	private HorizontalPanel creaPulsanti(RichiestaScambio richiesta) {
		Button accettaButton = new Button("Accetta");
		Button rifiutaButton = new Button("Rifiuta");
		accettaButton.addClickHandler(event -> scambioService.accetta(richiesta.getId(), dopoLaRisposta()));
		rifiutaButton.addClickHandler(event -> scambioService.rifiuta(richiesta.getId(), dopoLaRisposta()));
		HorizontalPanel pulsanti = new HorizontalPanel();
		pulsanti.setSpacing(5);
		pulsanti.add(accettaButton);
		pulsanti.add(rifiutaButton);
		return pulsanti;
	}

	/** Dopo "Accetta" o "Rifiuta" mostra il messaggio del server e ricarica la tabella. */
	private AsyncCallback<Esito> dopoLaRisposta() {
		return new AsyncCallback<Esito>() {
			@Override
			public void onSuccess(Esito esito) {
				carica(esito.getMessaggio());
			}

			@Override
			public void onFailure(Throwable errore) {
				messaggioLabel.setText("Errore di collegamento con il server. Riprova.");
			}
		};
	}

	private Button creaChatButton(RichiestaScambio richiesta) {
		Button chatButton = new Button("Chat");
		chatButton.addClickHandler(event -> new ChatGui(utente, richiesta).mostra());
		return chatButton;
	}

	/** Lo stato scritto come lo legge l'utente. La usa anche RichiesteInviateGui. */
	static String descrivi(StatoRichiesta stato) {
		switch (stato) {
			case IN_ATTESA: return "In attesa";
			case ACCETTATA: return "Accettata";
			case RIFIUTATA: return "Rifiutata";
			default: return "Completata";
		}
	}
}
