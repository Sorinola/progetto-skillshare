package it.unibo;

import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.TextArea;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.Annuncio;
import it.unibo.model.Esito;
import it.unibo.model.Utente;

/** La pagina per chiedere uno scambio all'autore di un annuncio. */
public class RichiediScambioGui {

	private final ScambioServiceAsync scambioService = GWT.create(ScambioService.class);

	private final Utente utente;
	private final Annuncio annuncio;

	private final TextArea propostaField = new TextArea();
	private final Button inviaButton = new Button("Invia richiesta");
	private final Label messaggioLabel = new Label();

	public RichiediScambioGui(Utente utente, Annuncio annuncio) {
		this.utente = utente;
		this.annuncio = annuncio;
	}

	public void mostra() {
		RootPanel.get().clear();

		VerticalPanel mainPanel = new VerticalPanel();
		mainPanel.setSpacing(10);
		mainPanel.setWidth("100%");
		mainPanel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);

		Button homeButton = new Button("Torna alla home");

		mainPanel.add(new HTML("<h1>Richiedi uno scambio</h1>"));
		mainPanel.add(new Label(annuncio.getTitolo() + " (di " + annuncio.getAutoreUsername() + ")"));
		mainPanel.add(new Label("In cambio chiede: " + annuncio.getControprestazione()));
		mainPanel.add(new Label("Cosa offri tu?"));
		mainPanel.add(propostaField);
		mainPanel.add(inviaButton);
		mainPanel.add(messaggioLabel);
		mainPanel.add(homeButton);
		RootPanel.get().add(mainPanel);

		inviaButton.addClickHandler(event -> invia());
		homeButton.addClickHandler(event -> new HomeGui(utente).mostra());
		propostaField.setFocus(true);
	}

	private void invia() {
		inviaButton.setEnabled(false);
		mostraMessaggio("", false);

		scambioService.inviaRichiesta(annuncio.getId(), propostaField.getText(), new AsyncCallback<Esito>() {
			@Override
			public void onSuccess(Esito esito) {
				// Se l'invio è riuscito il bottone resta spento: la richiesta è già partita.
				inviaButton.setEnabled(!esito.isRiuscito());
				mostraMessaggio(esito.getMessaggio(), !esito.isRiuscito());
			}

			@Override
			public void onFailure(Throwable errore) {
				inviaButton.setEnabled(true);
				mostraMessaggio("Errore di collegamento con il server. Riprova.", true);
			}
		});
	}

	private void mostraMessaggio(String testo, boolean errore) {
		messaggioLabel.setText(testo);
		messaggioLabel.setStyleName("serverResponseLabelError", errore);
	}
}
