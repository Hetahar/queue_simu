package controls;

import javafx.application.Platform;
import simu.framework.*;
import simu.model.*;
import view.*;

public class Controller implements IControllerForModel, IControllerForView{   // UUSI
	
	private IEngine engine;
	private ISimuUI ui;
	private final Finance finance;
	
	public Controller(ISimuUI ui) {
		this.ui = ui;
		this.finance = new Finance();
	}

	
	// Moottorin ohjausta:
		
	@Override
	public void startSimu(int tables, int chefs, int waiters) {
		engine = new MyEngine(this, tables, chefs, waiters); // luodaan uusi moottorisäie jokaista simulointia varten
		engine.setSimuTime(ui.getTime());
		engine.setDelay(ui.getDelay());
		ui.getVisu().emptyScreen();
		((Thread)engine).start();
		//((Thread)moottori).run(); // Ei missään tapauksessa näin. Miksi?		
	}
	
	@Override
	public void slowDown() { // hidastetaan moottorisäiettä
		engine.setDelay((long)(engine.getDelay()*1.10));
	}

	@Override
	public void addSpeed() { // nopeutetaan moottorisäiettä
		engine.setDelay((long)(engine.getDelay()*0.9));
	}
	
	
	
	// Simulointitulosten välittämistä käyttöliittymään.
	// Koska FX-ui:n päivitykset tulevat moottorisäikeestä, ne pitää ohjata JavaFX-säikeeseen:
		
	@Override
	public void showEndTime(double time) {
		Platform.runLater(()->ui.setEndTime(time));
	}

	
	@Override
	public void visualizeCustomer() {
		Platform.runLater(new Runnable(){
			public void run(){
				ui.getVisu().newCustomer();
			}
		});
	}



}
