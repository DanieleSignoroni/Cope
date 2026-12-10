package it.cope.thip.acquisti.ordineAC;

import it.thera.thip.acquisti.ordineAC.OrdineAcquistoRigaPrm;

/**
 * <p></p>
 *
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 10/12/2026
 * </p>
 */
/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72801    10/12/2026  DSSOF3   Prima stesura
 */
public class YOrdineAcquistoRigaPrm extends OrdineAcquistoRigaPrm {

    private boolean iPrezzoSpeciale = false;

    public boolean getPrezzoSpeciale() {
        return iPrezzoSpeciale;
    }

    public void setPrezzoSpeciale(boolean prezzoSpeciale) {
        iPrezzoSpeciale = prezzoSpeciale;
        setDirty();
    }
}
