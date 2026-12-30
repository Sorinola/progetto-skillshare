package it.unibo;

import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.Annuncio;
import it.unibo.model.Utente;

/** Il marketplace: gli annunci pubblicati dagli altri utenti, dal più recente. */
public class MarketplaceGui {

	private final AnnuncioServiceAsync annuncioService = GWT.create(AnnuncioService.class);

	private final Utente utente;
	private final VerticalPanel annunciPanel = new VerticalPanel();
	private final Label messaggioLabel = new Label();

	public MarketplaceGui(Utente utente) {
		this.utente = utente;
	}

	public void mostra() {
		RootPanel.get().clear();

		VerticalPanel mainPanel = new VerticalPanel();
		mainPanel.setSpacing(10);
		mainPanel.setWidth("100%");
		mainPanel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);

		Button homeButton = new Button("Torna alla home");
		annunciPanel.setSpacing(8);
		messaggioLabel.addStyleName("serverResponseLabelError");

		mainPanel.add(new HTML("<h1>Marketplace</h1>"));
		mainPanel.add(messaggioLabel);
		mainPanel.add(annunciPanel);
		mainPanel.add(homeButton);
		RootPanel.get().add(mainPanel);

		homeButton.addClickHandler(event -> new HomeGui(utente).mostra());
		caricaAnnunci();
	}

	private void caricaAnnunci() {
		annuncioService.getAltri(new AsyncCallback<List<Annuncio>>() {
			@Override
			public void onSuccess(List<Annuncio> annunci) {
				annunciPanel.clear();
				if (annunci.isEmpty()) {
					annunciPanel.add(new Label("Non ci sono ancora annunci di altri utenti."));
				}
				for (Annuncio annuncio : annunci) {
					annunciPanel.add(creaRiga(annuncio));
				}
			}

			@Override
			public void onFailure(Throwable errore) {
				messaggioLabel.setText("Impossibile caricare gli annunci. Riprova.");
			}
		});
	}

	/** Il riquadro con i dati di un annuncio e il bottone per richiedere lo scambio. */
	private VerticalPanel creaRiga(Annuncio annuncio) {
		VerticalPanel riga = new VerticalPanel();
		riga.addStyleName("annuncio");
		Label titolo = new Label(annuncio.getTitolo() + " (" + annuncio.getCompetenza() + ")");
		titolo.addStyleName("annuncioTitolo");
		riga.add(titolo);
		riga.add(new Label("Pubblicato da: " + annuncio.getAutoreUsername()));
		riga.add(new Label(annuncio.getDescrizione()));
		riga.add(new Label("Disponibilità: " + annuncio.getDisponibilita()));
		riga.add(new Label("In cambio chiede: " + annuncio.getControprestazione()));
		Button richiediButton = new Button("Richiedi scambio");
		richiediButton.addClickHandler(event -> new RichiediScambioGui(utente, annuncio).mostra());
		riga.add(richiediButton);
		return riga;
	}
}
