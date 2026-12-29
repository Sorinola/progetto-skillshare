package it.unibo;

import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HasHorizontalAlignment;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.PasswordTextBox;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.VerticalPanel;

import it.unibo.model.Esito;

/** La pagina con il modulo di registrazione. */
public class RegistrazioneGui {

	private final UtenteServiceAsync utenteService = GWT.create(UtenteService.class);

	private final TextBox usernameField = new TextBox();
	private final TextBox nomeField = new TextBox();
	private final PasswordTextBox passwordField = new PasswordTextBox();
	private final Button registratiButton = new Button("Registrati");
	private final Label messaggioLabel = new Label();

	public void mostra() {
		RootPanel.get().clear();

		VerticalPanel mainPanel = new VerticalPanel();
		mainPanel.setSpacing(10);
		mainPanel.setWidth("100%");
		mainPanel.setHorizontalAlignment(HasHorizontalAlignment.ALIGN_CENTER);

		Button loginButton = new Button("Hai già un account? Accedi");

		mainPanel.add(new HTML("<h1>Registrati a SkillShare</h1>"));
		mainPanel.add(new Label("Username"));
		mainPanel.add(usernameField);
		mainPanel.add(new Label("Nome"));
		mainPanel.add(nomeField);
		mainPanel.add(new Label("Password"));
		mainPanel.add(passwordField);
		mainPanel.add(registratiButton);
		mainPanel.add(messaggioLabel);
		mainPanel.add(loginButton);
		RootPanel.get().add(mainPanel);

		registratiButton.addClickHandler(event -> registra());
		loginButton.addClickHandler(event -> new LoginGui().mostra());
		usernameField.setFocus(true);
	}

	private void registra() {
		registratiButton.setEnabled(false);
		messaggioLabel.setText("Registrazione in corso...");

		utenteService.registra(usernameField.getText(), nomeField.getText(), passwordField.getText(),
				new AsyncCallback<Esito>() {
					@Override
					public void onSuccess(Esito esito) {
						registratiButton.setEnabled(true);
						if (esito.isRiuscito()) {
							usernameField.setText("");
							nomeField.setText("");
							passwordField.setText("");
						}
						mostraMessaggio(esito.getMessaggio(), !esito.isRiuscito());
					}

					@Override
					public void onFailure(Throwable errore) {
						registratiButton.setEnabled(true);
						mostraMessaggio("Errore di collegamento con il server. Riprova.", true);
					}
				});
	}

	private void mostraMessaggio(String testo, boolean errore) {
		messaggioLabel.setText(testo);
		messaggioLabel.setStyleName("serverResponseLabelError", errore);
	}
}
