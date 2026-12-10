package it.cope.thip.acquisti.documentoAC;

import java.sql.*;
import it.thera.thip.acquisti.documentoAC.*;
import com.thera.thermfw.base.*;

/**
 * <p>
 * Company: Softre Solutions<br>
 * Author: Giovanni Lumini<br>
 * Date: 13/01/2026
 * </p>
 */

/*
 * Revisions:
 * Number	Date		Owner	Description
 * 72305    20/01/2026  GLSOF3  Prima stesura
 * 72786	01/12/2026	DSSOF3	Cambiare CLASS_NAME da cope a softre.
 * 72801    10/12/2026  DSSOF3  Aggiunto il flag Prezzo speciale
 */

public class YDocumentoAcqRigaPrmTM extends DocumentoAcqRigaPrmTM {

  public static final String ID_DET_RIGA_DOC = "ID_DET_RIGA_DOC";

  public static final String CONTROLLATO = "CONTROLLATO";

  public static final String PREZZO_SPECIALE = "PREZZO_SPECIALE"; //72801

  public static final String TABLE_NAME_EXT = SystemParam.getSchema("THIPPERS") + "YDOCACQ_RIG_PRM_V01";

  private static final String CLASS_NAME = it.softre.thip.acquisti.documentoAC.YDocumentoAcqRigaPrm.class.getName();

  public YDocumentoAcqRigaPrmTM() throws SQLException {
    super();
  }

  protected void initialize() throws SQLException {
    super.initialize();
    setObjClassName(CLASS_NAME);
  }

  protected void initializeRelation() throws SQLException {
    super.initializeRelation();
    linkTable(TABLE_NAME_EXT);
    addAttributeOnTable("Controllato", CONTROLLATO, TABLE_NAME_EXT);
    addAttributeOnTable("PrezzoSpeciale", PREZZO_SPECIALE, TABLE_NAME_EXT); //72801

    getColumn(TABLE_NAME_EXT, ID_DET_RIGA_DOC).excludeFromUpdate();
    getColumn(TABLE_NAME_EXT, ID_DET_RIGA_DOC).excludeFromInsert();
  }
}
