package it.cope.thip.acquisti.ordineAC.web;

import it.thera.thip.acquisti.ordineAC.web.OrdAcqRigaPrmFormCustomizer;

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
public class YOrdineAcquistoRigaPrmFormCustomizer extends OrdAcqRigaPrmFormCustomizer {

    @Override
    public String getCustomizationFileName() {
        return "it/cope/thip/acquisti/ordineAC/xml/YOrdineAcquistoRigaPrm.xml";
    }
}
