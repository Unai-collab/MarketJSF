package bean.eredua;

import java.io.File;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.Part;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import businessLogic.BLFacade;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

@Named("sortuEskaintzaBean")
@RequestScoped
public class SortuEskaintzaBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private String tituloa;
    private String deskripzioa;
    private int egoera = 1;
    private float prezioa;
    private Date pubDate=new Date();
    private String sellerEmail = "seller3@gmail.com";
    private transient Part imageFile;

    public SortuEskaintzaBean() {}

    // Getters y Setters
    public String getTituloa() { return tituloa; }
    public void setTituloa(String tituloa) { this.tituloa = tituloa; }

    public String getDeskripzioa() { return deskripzioa; }
    public void setDeskripzioa(String deskripzioa) { this.deskripzioa = deskripzioa; }

    public int getEgoera() { return egoera; }
    public void setEgoera(int egoera) { this.egoera = egoera; }

    public float getPrezioa() { return prezioa; }
    public void setPrezioa(float prezioa) { this.prezioa = prezioa; }

    public Date getPubDate() { return pubDate; }
    public void setPubDate(Date data) { this.pubDate = data; }

    public String getSellerEmail() { return sellerEmail; }
    public void setSellerEmail(String sellerEmail) { this.sellerEmail = sellerEmail; }
    
    public Part getImageFile() { return imageFile; }
    public void setImageFile(Part imageFile) { this.imageFile = imageFile; }

    // oferta egiteko
    public String sortuEskaintza() {
    	FacesContext context = FacesContext.getCurrentInstance(); 
    	File tempFile = null;
    	try {
    		if (imageFile != null && imageFile.getSize() > 0) {
    			String realPath = context.getExternalContext().getRealPath("/resources/images/");
                File uploadDir = new File(realPath);
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }

                
                String filename = imageFile.getSubmittedFileName();
                tempFile = new File(uploadDir, filename);

               
                try (InputStream input = imageFile.getInputStream()) {
                    Files.copy(input, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            BLFacade facade = FacadeBean.getBusinessLogic();
            facade.createSale(tituloa, deskripzioa, egoera, prezioa, pubDate, sellerEmail, tempFile);
            
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Eskaintza ondo sortu da!", "Oferta ondo egin da."));
        } catch (SaleAlreadyExistException e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error:", "Eskaintza hau dagoeneko existitzen da."));
        } catch (MustBeLaterThanTodayException e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error:", "Data gaur baino beranduago izan behar da."));
        } catch (ParamNullException e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error:", "Eremu guztiak bete behar dira."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error:", e.getMessage()));
        }
        return null;
    }
}