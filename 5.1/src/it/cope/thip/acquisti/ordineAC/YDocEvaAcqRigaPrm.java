package it.cope.thip.acquisti.ordineAC;

import it.thera.thip.acquisti.ordineAC.DocEvaAcqRigaPrm;

/**
 * <p></p>
 *
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 01/12/2026
 * </p>
 */

/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72786    01/12/2026  DSSOF3   Prima stesura
 * 72801    10/12/2026  DSSOF3   Gestione di Prezzo speciale in evasione
 */

public class YDocEvaAcqRigaPrm extends DocEvaAcqRigaPrm{

	protected boolean iControllato = false;

	public void setControllato(boolean controllato) {
		this.iControllato = controllato;
		setDirty();
	}

	public boolean getControllato() {
		return iControllato;
	}

	//72801 <
	private boolean iPrezzoSpeciale = false;

	public boolean getPrezzoSpeciale() {
		return iPrezzoSpeciale;
	}

	public void setPrezzoSpeciale(boolean prezzoSpeciale) {
		iPrezzoSpeciale = prezzoSpeciale;
		setDirty();
	}
	//72801 >

}
