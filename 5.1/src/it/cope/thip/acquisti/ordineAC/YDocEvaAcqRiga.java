package it.cope.thip.acquisti.ordineAC;

import it.thera.thip.acquisti.ordineAC.DocEvaAcqRiga;
import it.thera.thip.acquisti.ordineAC.OrdineAcquistoRiga;

/**
 *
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
 * 72801    10/12/2026  DSSOF3   Gestione di Prezzo speciale in evasione
 */

public class YDocEvaAcqRiga extends DocEvaAcqRiga {

	@Override
	protected void aggiornaAttributiDaRigaOrdine(OrdineAcquistoRiga rigaOrdine) {
		super.aggiornaAttributiDaRigaOrdine(rigaOrdine);
		//72801 <
		if (rigaOrdine instanceof YOrdineAcquistoRigaPrm && getRigaDoc() instanceof YDocEvaAcqRigaPrm) {
			YOrdineAcquistoRigaPrm rigaOrdinePrm = (YOrdineAcquistoRigaPrm) rigaOrdine;
			YDocEvaAcqRigaPrm rigaDocumentoPrm = (YDocEvaAcqRigaPrm) getRigaDoc();
			rigaDocumentoPrm.setPrezzoSpeciale(rigaOrdinePrm.getPrezzoSpeciale());
		}
		//72801 >
	}
}
