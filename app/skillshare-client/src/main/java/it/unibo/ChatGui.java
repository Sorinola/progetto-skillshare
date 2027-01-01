package it.unibo;

import java.util.List;

import com.google.gwt.core.client.GWT;
import com.google.gwt.event.dom.client.KeyCodes;
import com.google.gwt.user.client.Timer;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.Esito;
import it.unibo.model.Messaggio;
import it.unibo.model.RichiestaScambio;
import it.unibo.model.Utente;

/** La chat tra i due utenti di una richiesta accettata. */
public class ChatGui {

	/** Ogni quanti millisecondi si controlla se ci sono messaggi nuovi. */
	private static final int INTERVALLO = 3000;

	private final ChatServiceAsync chatService = GWT.create(ChatService.class);

	private final Utente utente;
	private final RichiestaScambio richiesta;

	private final VerticalPanel messaggiPanel = new VerticalPanel();
	private final TextBox testoField = new TextBox();
	private final Button inviaButton = new Button("Invia");
	private final Label messaggioLabel = new Label();
	private final Timer timer = new Timer() {
		@Override
		public void run() {
			carica();
		}
	};

	public ChatGui(Utente utente, RichiestaScambio richiesta) {
		this.utente = utente;
		this.richiesta = richiesta;
	}

	public void mostra() {
		RootPanel.get().clear();

		VerticalPanel mainPanel = new VerticalPanel();
		mainPanel.setSpacing(10);
		mainPanel.setWidth("100%");
		mainPanel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);

		Button homeButton = new Button("Torna alla home");
		messaggiPanel.setSpacing(5);
		testoField.setVisibleLength(50);
		messaggioLabel.addStyleName("serverResponseLabelError");

		mainPanel.add(new HTML("<h1>Chat</h1>"));
		mainPanel.add(new Label("Stai scrivendo a " + altroUtente()));
		mainPanel.add(messaggiPanel);
		mainPanel.add(testoField);
		mainPanel.add(inviaButton);
		mainPanel.add(messaggioLabel);
		mainPanel.add(homeButton);
		RootPanel.get().add(mainPanel);

		inviaButton.addClickHandler(event -> invia());
		testoField.addKeyDownHandler(event -> {
			if (event.getNativeKeyCode() == KeyCodes.KEY_ENTER && inviaButton.isEnabled()) {
				invia();
			}
		});
		homeButton.addClickHandler(event -> {
			timer.cancel();
			new HomeGui(utente).mostra();
		});
		testoField.setFocus(true);
		carica();
		timer.scheduleRepeating(INTERVALLO);
	}

	private String altroUtente() {
		return richiesta.getRichiedenteUsername().equals(utente.getUsername())
				? richiesta.getDestinatarioUsername()
				: richiesta.getRichiedenteUsername();
	}

	private void invia() {
		inviaButton.setEnabled(false);
		chatService.inviaMessaggio(richiesta.getId(), testoField.getText(), new AsyncCallback<Esito>() {
			@Override
			public void onSuccess(Esito esito) {
				inviaButton.setEnabled(true);
				messaggioLabel.setText(esito.getMessaggio());
				if (esito.isRiuscito()) {
					testoField.setText("");
					carica();
				}
			}

			@Override
			public void onFailure(Throwable errore) {
				inviaButton.setEnabled(true);
				messaggioLabel.setText("Errore di collegamento con il server. Riprova.");
			}
		});
	}

	private void carica() {
		chatService.getMessaggi(richiesta.getId(), new AsyncCallback<List<Messaggio>>() {
			@Override
			public void onSuccess(List<Messaggio> messaggi) {
				messaggiPanel.clear();
				if (messaggi.isEmpty()) {
					messaggiPanel.add(new Label("Non ci sono ancora messaggi."));
				}
				for (Messaggio messaggio : messaggi) {
					messaggiPanel.add(new Label(messaggio.getMittenteUsername() + ": " + messaggio.getTesto()));
				}
			}

			@Override
			public void onFailure(Throwable errore) {
				messaggioLabel.setText("Impossibile caricare i messaggi.");
			}
		});
	}
}
