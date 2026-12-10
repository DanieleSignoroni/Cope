package it.cope.thip.acquisti.ordineAC;

import java.sql.SQLException; //72801

//72801 <
import com.thera.thermfw.base.SystemParam;
import it.thera.thip.acquisti.ordineAC.OrdineAcquistoRigaPrmTM;
//72801 >

/**
 * Gestisce la persistenza dell'indicatore di prezzo speciale sulla riga primaria.
 * <p>
 * Company: Softre Solutions<br>
 * Author: Daniele Signoroni<br>
 * Date: 10/12/2026
 * </p>
 */
/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72801    10/12/2026  DSSOF3   Collegata la tabella di estensione della riga primaria
 */
public class YOrdineAcquistoRigaPrmTM extends OrdineAcquistoRigaPrmTM {

    //72801 <
    private static final String CLASS_NAME = "it.cope.thip.acquisti.ordineAC.YOrdineAcquistoRigaPrm";
    private static final String TABLE_NAME_EXT = SystemParam.getSchema("THIPPERS") + "YORDACQ_RIG_PRM";
    private static final String PREZZO_SPECIALE = "PREZZO_SPECIALE";

    public YOrdineAcquistoRigaPrmTM() throws SQLException {
        super();
    }

    @Override
    protected void initialize() throws SQLException {
        super.initialize();
        setObjClassName(CLASS_NAME);
    }

    @Override
    protected void initializeRelation() throws SQLException {
        super.initializeRelation();
        linkTable(TABLE_NAME_EXT);
        addAttributeOnTable("PrezzoSpeciale", PREZZO_SPECIALE, TABLE_NAME_EXT);
    }
    //72801 >
}
