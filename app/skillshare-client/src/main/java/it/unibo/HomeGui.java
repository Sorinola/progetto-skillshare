package it.unibo;

import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.Utente;

/** La pagina principale di chi ha fatto il login. Da qui si aprono le altre funzionalità. */
public class HomeGui {

	private final UtenteServiceAsync utenteService = GWT.create(UtenteService.class);

	private final Utente utente;
	private final Label messaggioLabel = new Label();

	public HomeGui(Utente utente) {
		this.utente = utente;
	}

	public void mostra() {
		RootPanel.get().clear();

		VerticalPanel mainPanel = new VerticalPanel();
		mainPanel.setSpacing(10);
		mainPanel.setWidth("100%");
		mainPanel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);

		Button pubblicaButton = new Button("Pubblica annuncio");
		Button marketplaceButton = new Button("Marketplace");
		Button richiesteButton = new Button("Richieste ricevute");
		Button inviateButton = new Button("Richieste inviate");
		Button esciButton = new Button("Esci");

		mainPanel.add(new HTML("<h1>SkillShare</h1>"));
		mainPanel.add(new Label("Ciao, " + utente.getNome() + "!"));
		mainPanel.add(pubblicaButton);
		mainPanel.add(marketplaceButton);
		mainPanel.add(richiesteButton);
		mainPanel.add(inviateButton);
		mainPanel.add(esciButton);
		mainPanel.add(messaggioLabel);
		RootPanel.get().add(mainPanel);

		messaggioLabel.addStyleName("serverResponseLabelError");
		pubblicaButton.addClickHandler(event -> new PubblicaAnnuncioGui(utente).mostra());
		marketplaceButton.addClickHandler(event -> new MarketplaceGui(utente).mostra());
		richiesteButton.addClickHandler(event -> new RichiesteRicevuteGui(utente).mostra());
		inviateButton.addClickHandler(event -> new RichiesteInviateGui(utente).mostra());
		esciButton.addClickHandler(event -> esci());
	}

	private void esci() {
		utenteService.logout(new AsyncCallback<Void>() {
			@Override
			public void onSuccess(Void risultato) {
				new LoginGui().mostra();
			}

			@Override
			public void onFailure(Throwable errore) {
				messaggioLabel.setText("Errore di collegamento con il server. Riprova.");
			}
		});
	}
}
