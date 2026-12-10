package it.softre.thip.magazzino.movimenti;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import com.thera.thermfw.base.TimeUtils;
import com.thera.thermfw.base.Trace;
import com.thera.thermfw.persist.CachedStatement;
import com.thera.thermfw.persist.ConnectionManager;
import com.thera.thermfw.persist.Factory;
import com.thera.thermfw.persist.KeyHelper;

import it.softre.thip.acquisti.documentoAC.YDocumentoAcqRigaPrm; //72801
import it.thera.thip.acquisti.documentoAC.DocumentoAcqRigaPrm;
import it.thera.thip.acquisti.documentoAC.DocumentoAcquisto;
import it.thera.thip.base.articolo.ArticoloCosto;
import it.thera.thip.base.articolo.ArticoloCostoGrid;
import it.thera.thip.base.articolo.ArticoloCostoTM;
import it.thera.thip.base.azienda.Azienda;
import it.thera.thip.base.generale.ParametroPsn;
import it.thera.thip.base.listini.ListinoAcquistoRiga;
import it.thera.thip.base.listini.ListinoAcquistoScaglione;
import it.thera.thip.base.listini.ListinoAcquistoTestata;
import it.thera.thip.base.listini.ListinoAcquistoTestataFornitore;
import it.thera.thip.cs.DatiComuniEstesi;
import it.thera.thip.magazzino.movimenti.CausaleMovAcquisto;
import it.thera.thip.magazzino.movimenti.CausaleMovGenerico;
import it.thera.thip.magazzino.movimenti.CausaleMovimentoMagazzino;
import it.thera.thip.magazzino.movimenti.MovimentoMagazzino;

/**
 * 
 * @author daniele.signoroni
 *	70516	TBSOF3	13/04/2022	Prima stesura
 *			DSSOF3	17/05/2022	Testato il null della CausaleMovGenerico nella save
 *			DSSOF3	06/06/2022	Costo ultimo in listino acquisto, prima stesura
 *	70686	TBSOF3	03/10/2022	Modificato il funzionamento sulla creazione dei record in base alle date
 *	71024	TBSOF3	28/03/2023	Correzioni alle ricerche sulle date di validita dei listini
 *	71071	TBSOF3	08/05/2023	Se il costo fosse null o zero, non si devono aggiornare il listino e costo ultimo articolo
 *	71093	TBSOF3	22/05/2023	Settata la data inizio validita in articolo costo uguale a quella della data di registrazione del movimento di magazzino
 */
/*
 * Revisions:
 * Number   Date        Owner    Description
 * 72801    10/12/2026  DSSOF3   Escluso il prezzo speciale dal costo ultimo
 */

public class YMovimentoMagazzino extends MovimentoMagazzino {

	@Override
	public int save() throws SQLException {
		int rc = super.save();
		if(rc > 0 && getCosPrzValPrmEff() != null && getCosPrzValPrmEff().compareTo(BigDecimal.ZERO) > 0) {
			aggiornamentoCostoUltimo();
		}
		return rc;
	}

	protected void aggiornamentoCostoUltimo() {
		try {
			String key = KeyHelper.buildObjectKey(new String [] {Azienda.getAziendaCorrente().trim(), getCodiceCauMovimMagaz().trim()});
			CausaleMovGenerico cauMovGen = (CausaleMovGenerico) CausaleMovGenerico.elementWithKey(CausaleMovGenerico.class, key, 0);
			CausaleMovAcquisto cauMov = (CausaleMovAcquisto) CausaleMovAcquisto.elementWithKey(CausaleMovAcquisto.class, key, 0);
			String aggiornaCostoUltimo = ParametroPsn.getValoreParametroPsn("YAggiornaCostoUltimo", "AttivaCostoUltimo") != null ? ParametroPsn.getValoreParametroPsn("YAggiornaCostoUltimo", "AttivaCostoUltimo") : "";
			String aggiornaListinoFornitore = ParametroPsn.getValoreParametroPsn("YAggiornaListinoFornitore", "AttivaListinoFornitore") != null ? ParametroPsn.getValoreParametroPsn("YAggiornaListinoFornitore", "AttivaListinoFornitore") : "";
			if(cauMov != null) {
				if(cauMov.getSostituzCostoUltimo() && aggiornaCostoUltimo.equals("Y")){
					creaArtCosGrid();
				}
				if(cauMov.getSostituzCostoUltimo() && aggiornaListinoFornitore.equals("Y")){
					aggiornamentoListinoFornitore();
				}
			}
			if(cauMovGen != null) {
				if(cauMovGen.getSostituzCostoUltimo() && aggiornaCostoUltimo.equals("Y")){
					creaArtCosGrid();
				}
				if(cauMovGen.getSostituzCostoUltimo() && aggiornaListinoFornitore.equals("Y")){
					aggiornamentoListinoFornitore();
				}
			}
		}catch (Exception e) {
			e.printStackTrace(Trace.excStream);
		}
	}

	//72801 <
	public boolean isPrezzoSpecialeDocumentoAcquisto() throws SQLException {
		if (getTipoMovimMagaz() != CausaleMovimentoMagazzino.ACQUISTO) {
			return false;
		}
		DocumentoAcqRigaPrm docAcqRigPrm = (DocumentoAcqRigaPrm) DocumentoAcqRigaPrm.elementWithKey(DocumentoAcqRigaPrm.class, KeyHelper.buildObjectKey(new String[] { Azienda.getAziendaCorrente(), getCodiceAnnoFiscale(), getNumeroDocumento(), getNumRigaDocumento().toString() }), 0);
		return docAcqRigPrm instanceof YDocumentoAcqRigaPrm && ((YDocumentoAcqRigaPrm) docAcqRigPrm).getPrezzoSpeciale();
	}
	//72801 >

	@SuppressWarnings({ "rawtypes"})
	public void creaArtCosGrid() {
		try {
			//72801 <
			if (isPrezzoSpecialeDocumentoAcquisto()) {
				return;
			}
			//72801 >
			String parametro = ParametroPsn.getValoreParametroPsn("YCostoUltimo", "YTipoCosto");
			String where = ArticoloCostoTM.ID_ARTICOLO+" = '"+getCodiceArticolo()+"' AND "+ArticoloCostoTM.R_TIPO_COSTO+" = '"+parametro+"' "; 
			where += " AND "+ArticoloCostoTM.ID_AZIENDA+" = '"+getCodiceAzienda()+"' ";
			String orderBy = ArticoloCostoTM.DATA_COSTO+" DESC";
			List articoli = ArticoloCostoGrid.retrieveList(where, orderBy, false);
			if(articoli.size() > 0) {
				ArticoloCosto articoloCosto = (ArticoloCosto) articoli.get(0);
				if(!(articoloCosto.getCosto().compareTo(getCosPrzValPrmEff()) == 0)) {	
					if(articoloCosto.getDataCosto().compareTo(getDtaRegistrazione()) == 0) {
						articoloCosto.setCosto(getCosPrzValPrmEff());
						updateTimestamp(articoloCosto);
						articoloCosto.save();
					}else if(articoloCosto.getDataCosto().compareTo(getDtaRegistrazione()) > 0 ) {
						where = " "+ArticoloCostoTM.ID_ARTICOLO+" = '"+getCodiceArticolo()+"' AND "+ArticoloCostoTM.R_TIPO_COSTO+" = '"+parametro+"' AND "+ArticoloCostoTM.DATA_COSTO+" = "+ConnectionManager.getCurrentDatabase().getLiteral(getDtaRegistrazione())+" ";
						where += " AND "+ArticoloCostoTM.ID_AZIENDA+" = '"+getCodiceAzienda()+"' ";
						orderBy = " DATA_COSTO DESC";
						List ar = ArticoloCostoGrid.retrieveList(where, orderBy, false);
						if(ar.size() > 0) {
							articoloCosto = (ArticoloCosto) ar.get(0);
							articoloCosto.setCosto(getCosPrzValPrmEff() != null ? getCosPrzValPrmEff() : BigDecimal.ZERO);
							updateTimestamp(articoloCosto);
							articoloCosto.save();
						}else {
							creaNuovoArtCosGrid(parametro, getDtaRegistrazione());
						}
					}else{
						creaNuovoArtCosGrid(parametro, getDtaRegistrazione());
					}
				}
			}else {
				creaNuovoArtCosGrid(parametro, getDtaRegistrazione());				
			}
		}catch (Exception e) {
			e.printStackTrace(Trace.excStream);
		}
	}

	public void creaNuovoArtCosGrid(String parametro, Date date) {
		try {
			ArticoloCosto articolo = (ArticoloCosto) Factory.createObject(ArticoloCosto.class);
			articolo.setIdArticolo(getCodiceArticolo());
			articolo.setCosto(getCosPrzValPrmEff() != null ? getCosPrzValPrmEff() : BigDecimal.ZERO);
			articolo.setIdTipoCosto(parametro);
			articolo.setIdVersione(getVersione().getIdVersione());
			articolo.setDataCosto(date);
			articolo.getDatiComuni().setTimestampCrz(TimeUtils.getCurrentTimestamp());
			articolo.save();
		} catch (SQLException e) {
			e.printStackTrace(Trace.excStream);
		}
	}

	protected void updateTimestamp(ArticoloCosto art) {
		try {
			String update = "UPDATE THIP.ARTICOLO_COSTI SET TIMESTAMP_CRZ = "+ConnectionManager.getCurrentDatabase().getLiteral(TimeUtils.getCurrentTimestamp())+"  WHERE ID_ARTICOLO='" + art.getIdArticolo() + "' AND ID_AZIENDA='" + Azienda.getAziendaCorrente() + "' AND DATA_COSTO >= "+ConnectionManager.getCurrentDatabase().getLiteral(art.getDataCosto())+" ";
			CachedStatement cs = new CachedStatement(update);
			cs.executeUpdate();
			cs.free();
		} catch (SQLException e) {
			e.printStackTrace(Trace.excStream);
		}
	}

	/**
	 * 70516	DSSOF3	06/06/2022	Metodo aggiornamento listino acquisto.
	 */
	@SuppressWarnings({ "unchecked" })
	public void aggiornamentoListinoFornitore() {
		try {
			if(getTipoMovimMagaz() == CausaleMovimentoMagazzino.ACQUISTO) {
				DocumentoAcqRigaPrm docAcqRigPrm = (DocumentoAcqRigaPrm) DocumentoAcqRigaPrm.elementWithKey(DocumentoAcqRigaPrm.class, KeyHelper.buildObjectKey(new String[] { Azienda.getAziendaCorrente(), getCodiceAnnoFiscale(), getNumeroDocumento(), getNumRigaDocumento().toString() }), 0);
				if(docAcqRigPrm != null) {
					ListinoAcquistoTestata listinoAcquistoTestata = cercaTestataListinoAcquistoFornitore(docAcqRigPrm);
					if(listinoAcquistoTestata != null) {
						ListinoAcquistoRiga listinoAcquistoRiga = cercaRigaListinoAcquistoFornitore(listinoAcquistoTestata, docAcqRigPrm);
						listinoAcquistoTestata.getRighe().add(listinoAcquistoRiga);
						listinoAcquistoTestata.save();
						listinoAcquistoRiga.save();
					}
				}
			}
		}catch(Exception e) {
			e.printStackTrace(Trace.excStream);
		}
	}

	/**
	 * 70516	DSSOF3	06/06/2022	Metodo per cercare la testata del listino acquisto.
	 * 								 Se il record e' uno, prendo quello.
	 * 								 Se il record non esiste, lo vado a creare.
	 * 								 Se ci sono piu' record, stampo un errore.
	 */
	@SuppressWarnings({ "rawtypes", "static-access" })
	public ListinoAcquistoTestata cercaTestataListinoAcquistoFornitore(DocumentoAcqRigaPrm docAcqRigPrm) {
		ListinoAcquistoTestata listinoAcqFornNuovo = null;
		try {
			String where = " ID_AZIENDA = '" + docAcqRigPrm.getIdAzienda() + "'"
					+ " AND TIPO_LST_TES = '2' AND STATO = '"+DatiComuniEstesi.VALIDO+"' AND R_FORNITORE = '" + getCodiceFornitore() + "' "
					+ " AND DATA_FIN_VALID > "+ConnectionManager.getCurrentDatabase().getLiteral(TimeUtils.getCurrentDate())+" ";
			if(docAcqRigPrm.getIdListino() != null)
				where += "AND ID_LISTINO = '" + docAcqRigPrm.getIdListino() + "'";
			Vector vettoreTestateListino = listinoAcqFornNuovo.retrieveList(ListinoAcquistoTestata.class, where, "", false);
			switch(vettoreTestateListino.size()) {
			case 1:
				listinoAcqFornNuovo = (ListinoAcquistoTestata) vettoreTestateListino.get(0);
				break;
			case 0:
				listinoAcqFornNuovo = creaTestataListinoAcquisto();
				break;
			default:
				listinoAcqFornNuovo = (ListinoAcquistoTestata) vettoreTestateListino.get(0);;
			}
		}catch(Exception e) {
			e.printStackTrace();
		}
		return listinoAcqFornNuovo;
	}

	/**
	 * 70516	DSSOF3	06/06/2022	Metodo per cercare la riga del listino acquisto.
	 * 								 Se il record e' uno, prendo quelloe lo aggiorno.
	 * 								 Se il record non esiste, lo vado a creare.
	 * 								 Se ci sono piu' record, stampo un errore.
	 */
	@SuppressWarnings({ "static-access", "rawtypes" })
	public ListinoAcquistoRiga cercaRigaListinoAcquistoFornitore(ListinoAcquistoTestata listinoAcquistoTestata, DocumentoAcqRigaPrm docAcqRigPrm){
		ListinoAcquistoRiga listinoAcquistoRiga = null;
		try {
			String where = "ID_AZIENDA = '" + listinoAcquistoTestata.getIdAzienda() + "' AND ID_LISTINO = '" + listinoAcquistoTestata.getIdListino() + "'"
					+ " AND ID_TESTATA = '" + listinoAcquistoTestata.getIdTestata() + "' AND TIPO_LST_RIG = '1' AND STATO = 'V'"
					+ " AND R_ARTICOLO = '" + getCodiceArticolo() + "' AND DATA_FIN_VALID > " + ConnectionManager.getCurrentDatabase().getLiteral(TimeUtils.getCurrentDate()) + " AND DATA_INZ_VALID = "+ConnectionManager.getCurrentDatabase().getLiteral(TimeUtils.getCurrentDate())+" ";
			if(getConfigurazione() != null && getIdEsternoConfig() != null && !getIdEsternoConfig().equals("DUMMY")) {
				where += " AND R_CONFIGURAZIONE = '" + getConfigurazione().getIdConfigurazione() + "' ";
			}
			if(docAcqRigPrm.getRiferimentoUMPrezzo() == 'A') {
				where += " AND R_UNITA_MISURA = '" + docAcqRigPrm.getIdUMRif() + "'";
			}else if(docAcqRigPrm.getRiferimentoUMPrezzo() == 'M') {
				where += " AND R_UNITA_MISURA = '" + getCodiceUnitaMisura() + "'";
			}
			Vector vettoreTestateListino = listinoAcquistoRiga.retrieveList(where, "", false);
			switch(vettoreTestateListino.size()) {
			case 1:
				listinoAcquistoRiga = (ListinoAcquistoRiga) vettoreTestateListino.get(0);
				aggiornaRigaListinoAcquisto(listinoAcquistoRiga, docAcqRigPrm);
				break;
			case 0:
				listinoAcquistoRiga = creaRigaListinoAcquisto(listinoAcquistoTestata, docAcqRigPrm);
				break;
			default:
				listinoAcquistoRiga = (ListinoAcquistoRiga) vettoreTestateListino.get(0);
				aggiornaRigaListinoAcquisto(listinoAcquistoRiga, docAcqRigPrm);
			}
		} catch(Exception e) {
			e.printStackTrace(Trace.excStream);
		}
		return listinoAcquistoRiga;
	}

	/**
	 * 70516	DSSOF3	06/06/2022	Creazione della testata listino acquisto.
	 */
	public ListinoAcquistoTestataFornitore creaTestataListinoAcquisto() throws ParseException {
		Date date = TimeUtils.getCurrentDate();
		ListinoAcquistoTestataFornitore listinoAcquisto = (ListinoAcquistoTestataFornitore) Factory.createObject(ListinoAcquistoTestataFornitore.class);
		listinoAcquisto.setIdAzienda(Azienda.getAziendaCorrente());
		listinoAcquisto.setIdListino("ACQ");
		listinoAcquisto.setTipoTestata('2');
		listinoAcquisto.setRFornitore(getCodiceFornitore());
		listinoAcquisto.setDataInzioValidita(date);			
		date = Date.valueOf("9999-12-31");
		listinoAcquisto.setDataFineValidita(date);
		return listinoAcquisto;

	}

	/**
	 * 70516	DSSOF3	06/06/2022	Creazione della riga listino acquisto, e creazione scaglione.
	 */
	@SuppressWarnings({ "unchecked" })
	public ListinoAcquistoRiga creaRigaListinoAcquisto(ListinoAcquistoTestata listinoAcquistoTestata, DocumentoAcqRigaPrm docAcqRigPrm) {
		Date date = TimeUtils.getCurrentDate();
		ListinoAcquistoRiga listinoAcquistoRiga = (ListinoAcquistoRiga) Factory.createObject(ListinoAcquistoRiga.class);
		listinoAcquistoRiga.setListinoTestata(listinoAcquistoTestata);
		listinoAcquistoRiga.setDataInizioValidita(date);		
		listinoAcquistoRiga.setRArticolo(getCodiceArticolo());
		listinoAcquistoRiga.setTipologiaRiga('1');
		if(docAcqRigPrm.getRiferimentoUMPrezzo() == 'A')
			listinoAcquistoRiga.setRUnitaMisura(docAcqRigPrm.getIdUMRif());
		else if(docAcqRigPrm.getRiferimentoUMPrezzo() == 'M')
			listinoAcquistoRiga.setRUnitaMisura(getCodiceUnitaMisura());
		date = Date.valueOf("9999-12-31");
		listinoAcquistoRiga.setDataFineValidita(date);
		listinoAcquistoRiga.getScaglioni().add(creaScaglioneRigaListino(listinoAcquistoRiga, docAcqRigPrm));
		return listinoAcquistoRiga;
	}

	/**
	 * 70516	DSSOF3	06/06/2022	Aggiornamento della riga listino acquisto, tramite la qta'
	 * 								 massima dello scaglione.
	 *								 se la valuta della testata DocumentoAcquisto <> EUR oppure UM_PRM<>UM_ACQ allora uso COS_PRZ_EFF_EST
	 * 								 se la valuta della testata DocumentoAcquisto = EUR e UM_PRM=UM_ACQ allora uso COS_PRZ_EFF_PRM
	 * 								 altrimenti uso la colonna PRZ_RIFERIMENTO (THIP.MOVIM_MAGAZ)
	 */
	@SuppressWarnings("rawtypes")
	public void aggiornaRigaListinoAcquisto(ListinoAcquistoRiga listinoAcquistoRiga, DocumentoAcqRigaPrm docAcqRigPrm) {
		Date date = TimeUtils.getCurrentDate();
		listinoAcquistoRiga.setDataInizioValidita(date);	
		Iterator iterScaglioni = listinoAcquistoRiga.getScaglioni().iterator();
		ListinoAcquistoScaglione scaglioneListinoAcquistoRiga = null;
		while(iterScaglioni.hasNext()) {
			scaglioneListinoAcquistoRiga = (ListinoAcquistoScaglione) iterScaglioni.next();
			BigDecimal qtaMovimentata = getQuantita();
			BigDecimal qtaMassima = scaglioneListinoAcquistoRiga.getQuantitaMassima();
			if(qtaMovimentata.compareTo(qtaMassima) < 0) {
				break;
			}
		}
		DocumentoAcquisto docAcq = (DocumentoAcquisto) docAcqRigPrm.getTestata();
		if(!(docAcq.getIdValuta().equals("EUR") && getCodiceUnitaMisura().equals(docAcqRigPrm.getIdUMRif()))){
			scaglioneListinoAcquistoRiga.setPrezzo(getCosPrzValEstEff());
		}else if(docAcq.getIdValuta().equals("EUR") && getCodiceUnitaMisura().equals(docAcqRigPrm.getIdUMRif())){
			scaglioneListinoAcquistoRiga.setPrezzo(getCosPrzValPrmEff());
		}
		scaglioneListinoAcquistoRiga.setScontoArticolo1(BigDecimal.ZERO);
		scaglioneListinoAcquistoRiga.setScontoArticolo2(BigDecimal.ZERO);
		scaglioneListinoAcquistoRiga.setMaggiorazione(BigDecimal.ZERO);
	}

	/**
	 * 70516	DSSOF3	06/06/2022	Creazione dello scaglione.
	 * 								 se la valuta della testata DocumentoAcquisto <> EUR oppure UM_PRM<>UM_ACQ allora uso COS_PRZ_EFF_EST
	 * 								 se la valuta della testata DocumentoAcquisto = EUR e UM_PRM=UM_ACQ allora uso COS_PRZ_EFF_PRM
	 * 								 altrimenti uso la colonna PRZ_RIFERIMENTO (THIP.MOVIM_MAGAZ)
	 */
	public ListinoAcquistoScaglione creaScaglioneRigaListino(ListinoAcquistoRiga listinoAcquistoRiga, DocumentoAcqRigaPrm docAcqRigPrm) {
		ListinoAcquistoScaglione scaglioneListinoAcquistoRiga = (ListinoAcquistoScaglione) Factory.createObject(ListinoAcquistoScaglione.class);
		scaglioneListinoAcquistoRiga.setListinoAcquistoRiga(listinoAcquistoRiga);
		scaglioneListinoAcquistoRiga.setQuantitaMassima(BigDecimal.valueOf(9999999.99));
		scaglioneListinoAcquistoRiga.setAzzeraScontiCliFor(true);
		scaglioneListinoAcquistoRiga.setContinuaRcrSconto(false);
		DocumentoAcquisto docAcq = (DocumentoAcquisto) docAcqRigPrm.getTestata();
		if(!(docAcq.getIdValuta().equals("EUR") && getCodiceUnitaMisura().equals(docAcqRigPrm.getIdUMRif()))){
			scaglioneListinoAcquistoRiga.setPrezzo(getCosPrzValEstEff());
		}else if(docAcq.getIdValuta().equals("EUR") && getCodiceUnitaMisura().equals(docAcqRigPrm.getIdUMRif())){
			scaglioneListinoAcquistoRiga.setPrezzo(getCosPrzValPrmEff());
		}
		scaglioneListinoAcquistoRiga.setScontoArticolo1(BigDecimal.ZERO);
		scaglioneListinoAcquistoRiga.setScontoArticolo2(BigDecimal.ZERO);
		scaglioneListinoAcquistoRiga.setMaggiorazione(BigDecimal.ZERO);
		return scaglioneListinoAcquistoRiga;
	}

}