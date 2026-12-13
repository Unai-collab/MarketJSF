package bean.eredua;

import java.io.Serializable;
import java.util.List;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import businessLogic.BLFacade;
import domain.Sale;

@Named("prezioaKontsultatuBean")
@SessionScoped
public class PrezioaKontsultatuBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private float prezioa;
    private List<Sale> eskaintzak;
    private Sale aukeratutakoEskaintza;

    public PrezioaKontsultatuBean() {}

    public float getPrezioa() {
        return prezioa;
    }

    public void setPrezioa(float prezioa) {
        this.prezioa = prezioa;
    }

    public List<Sale> getEskaintzak() {
        return eskaintzak;
    }

    public void setEskaintzak(List<Sale> eskaintzak) {
        this.eskaintzak = eskaintzak;
    }

    public Sale getAukeratutakoEskaintza() {
        return aukeratutakoEskaintza;
    }

    public void setAukeratutakoEskaintza(Sale aukeratutakoEskaintza) {
        this.aukeratutakoEskaintza = aukeratutakoEskaintza;
    }

    public String bilatu() {
        BLFacade facade = FacadeBean.getBusinessLogic();
        eskaintzak = facade.getSalesByPrice(prezioa);
        aukeratutakoEskaintza = null;
        return null;
    }

    public String ikusiEskaintza(Sale sale) {
        this.aukeratutakoEskaintza = sale;
        return "PrezioaIkusi.xhtml?faces-redirect=true";
    }
}