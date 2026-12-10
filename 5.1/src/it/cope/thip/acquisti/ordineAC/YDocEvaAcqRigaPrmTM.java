package it.cope.thip.acquisti.ordineAC;

import java.sql.SQLException;

import it.cope.thip.acquisti.documentoAC.YDocumentoAcqRigaPrmTM;
import it.thera.thip.acquisti.documentoAC.DocumentoAcqRigaPrmTM;
import it.thera.thip.acquisti.ordineAC.DocEvaAcqRigaPrmTM;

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

public class YDocEvaAcqRigaPrmTM extends DocEvaAcqRigaPrmTM{

	public YDocEvaAcqRigaPrmTM() throws SQLException {
		super();
	}

	protected void initialize() throws SQLException {
		super.initialize();
		setObjClassName(YDocEvaAcqRigaPrm.class.getName());
	}

	protected void initializeRelation() throws SQLException {
		super.initializeRelation();
		linkTable(YDocumentoAcqRigaPrmTM.TABLE_NAME_EXT, getExtensioneColumnList());
		addAttributeOnTable("Controllato", YDocumentoAcqRigaPrmTM.CONTROLLATO, YDocumentoAcqRigaPrmTM.TABLE_NAME_EXT);
		addAttributeOnTable("PrezzoSpeciale", YDocumentoAcqRigaPrmTM.PREZZO_SPECIALE, YDocumentoAcqRigaPrmTM.TABLE_NAME_EXT); //72801
	}

	/**
	 * Indico tutte le  colonne presenti nella tabella estesa.
	 * @return Lista delle colonne, e.g ID_AZIENDA + ", " + ID_ANNO_DOC etc..
	 */
	public String getExtensioneColumnList() {
		return DocumentoAcqRigaPrmTM.ID_AZIENDA + ", "
				+ DocumentoAcqRigaPrmTM.ID_ANNO_DOC + ", "
				+ DocumentoAcqRigaPrmTM.ID_NUMERO_DOC + ", "
				+ DocumentoAcqRigaPrmTM.ID_RIGA_DOC + ", "
				//72801 <
				+ YDocumentoAcqRigaPrmTM.CONTROLLATO + ", "
				+ YDocumentoAcqRigaPrmTM.PREZZO_SPECIALE;
				//72801 >
	}

}
