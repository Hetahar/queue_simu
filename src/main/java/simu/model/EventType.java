package simu.model;

import simu.framework.IEventType;

public enum EventType implements IEventType{
	ARR1, // asiakas saapuu
	ARR2, // noutotilaus saapuu
	SEAT, // asiakas siirtyy pöytään
	ORDER, // asiakkaan tarjoilu (ruokatilaus + juomat)
	READ, // noutotilauksen välitys keittiölle
	PREP, // kokki valmistaa pizzaa uunia varten
	OVEN, // pizza paistuu uunissa
	SERVE, // Tarjoilija tuo pizzat asiakkaalle
	PACK, // Tarjoilija pakkaa pizzat noutotilausta varten
	EAT, // Asiakas syö pizzan
	PAY, // Asiakas maksaa ja poistuu
	READY // Noutotilaus on valmis (tarpeellinen palveluajan laskemiseen)
}
