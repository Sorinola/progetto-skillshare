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
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.Annuncio;
import it.unibo.model.RichiestaScambio;
import it.unibo.model.StatoRichiesta;
import it.unibo.model.Utente;

/** La pagina con le richieste di scambio inviate dall'utente e il loro stato. */
public class RichiesteInviateGui {

	private final ScambioServiceAsync scambioService = GWT.create(ScambioService.class);
	private final AnnuncioServiceAsync annuncioService = GWT.create(AnnuncioService.class);

	private final Utente utente;
	private final FlexTable tabella = new FlexTable();
	private final Label messaggioLabel = new Label("Caricamento...");

	/** Per ogni id di annuncio, il suo titolo: le richieste contengono solo l'id. */
	private final Map<String, String> titoli = new HashMap<>();

	public RichiesteInviateGui(Utente utente) {
		this.utente = utente;
	}

	public void mostra() {
		RootPanel.get().clear();

		VerticalPanel mainPanel = new VerticalPanel();
		mainPanel.setSpacing(10);
		mainPanel.setWidth("100%");
		mainPanel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);

		Button homeButton = new Button("Torna alla home");

		mainPanel.add(new HTML("<h1>Richieste inviate</h1>"));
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
		annuncioService.getAltri(new AsyncCallback<List<Annuncio>>() {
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
		scambioService.getInviate(new AsyncCallback<List<RichiestaScambio>>() {
			@Override
			public void onSuccess(List<RichiestaScambio> richieste) {
				messaggioLabel.setText(richieste.isEmpty() ? "Non hai ancora inviato richieste." : messaggio);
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
		tabella.setText(0, 1, "A");
		tabella.setText(0, 2, "Cosa offri");
		tabella.setText(0, 3, "Stato");
		int riga = 1;
		for (RichiestaScambio richiesta : richieste) {
			String titolo = titoli.get(richiesta.getAnnuncioId());
			tabella.setText(riga, 0, titolo == null ? "(annuncio eliminato)" : titolo);
			tabella.setText(riga, 1, richiesta.getDestinatarioUsername());
			tabella.setText(riga, 2, richiesta.getProposta());
			tabella.setText(riga, 3, RichiesteRicevuteGui.descrivi(richiesta.getStato()));
			if (richiesta.getStato() == StatoRichiesta.ACCETTATA) {
				tabella.setWidget(riga, 4, creaChatButton(richiesta));
			}
			riga++;
		}
	}

	private Button creaChatButton(RichiestaScambio richiesta) {
		Button chatButton = new Button("Chat");
		chatButton.addClickHandler(event -> new ChatGui(utente, richiesta).mostra());
		return chatButton;
	}
}
