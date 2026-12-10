package it.cope.thip.acquisti.ordineAC;

import it.thera.thip.acquisti.ordineAC.OrdineAcquistoRigaPrm; //72801

/**
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 10/12/2026
 * </p>
 */
/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72801    10/12/2026  DSSOF3   Aggiunto l'attributo Prezzo speciale
 */

public class YOrdineAcquistoRigaPrm extends OrdineAcquistoRigaPrm {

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
