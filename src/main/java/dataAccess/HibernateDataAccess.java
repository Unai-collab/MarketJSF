package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;

import javax.imageio.ImageIO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import configuration.UtilDate;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

public class HibernateDataAccess {
    private static final int baseSize = 160;
    private static final String basePath = "src/main/resources/images/";

    public HibernateDataAccess() {
        if (getSales("").isEmpty()) {
            initializeDB();
        }
    }

    public void initializeDB() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez");
            Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga");
            Seller seller3 = new Seller("seller3@gmail.com", "Test Seller");

            Date today = UtilDate.trim(new Date());

            seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2, today, null);
            seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 20, 2, today, null);
            seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1, today, null);

            seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
            seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
            seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
            seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

            seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

            em.persist(seller1);
            em.persist(seller2);
            em.persist(seller3);

            em.getTransaction().commit();
            System.out.println("Hibernate DB initialized");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail, File file)
            throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

        if (title == null || description == null || pubDate == null || sellerEmail == null) {
            throw new ParamNullException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ParamNullException"));
        }
        if (pubDate.before(UtilDate.trim(new Date()))) {
            throw new MustBeLaterThanTodayException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorSaleMustBeLaterThanToday"));
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Seller seller = em.find(Seller.class, sellerEmail);
            if (seller == null) {
                em.getTransaction().rollback();
                return null;
            }
            if (seller.doesSaleExists(title)) {
                em.getTransaction().rollback();
                throw new SaleAlreadyExistException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.SaleAlreadyExist"));
            }

            Sale sale = seller.addSale(title, description, status, price, pubDate, file);
            em.persist(sale);

            em.getTransaction().commit();
            return sale;
        } catch (SaleAlreadyExistException e) {
            throw e;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return null;
        } finally {
            em.close();
        }
    }

    public List<Sale> getSales(String desc) {
        EntityManager em = JPAUtil.getEntityManager();
        List<Sale> res = new ArrayList<Sale>();
        try {
            em.getTransaction().begin();
            TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc", Sale.class);
            query.setParameter("desc", "%" + desc + "%");
            res = query.getResultList();
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
        return res;
    }

    public List<Sale> getPublishedSales(String desc, Date pubDate) {
        EntityManager em = JPAUtil.getEntityManager();
        List<Sale> res = new ArrayList<Sale>();
        try {
            em.getTransaction().begin();
            TypedQuery<Sale> query = em.createQuery(
                    "SELECT s FROM Sale s WHERE s.title LIKE :desc AND s.pubDate <= :pubDate", Sale.class);
            query.setParameter("desc", "%" + desc + "%");
            query.setParameter("pubDate", pubDate);
            res = query.getResultList();
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
        return res;
    }

    public List<Sale> getSalesByPrice(float price) {
        EntityManager em = JPAUtil.getEntityManager();
        List<Sale> res = new ArrayList<Sale>();
        try {
            em.getTransaction().begin();
            TypedQuery<Sale> query = em.createQuery("SELECT s FROM Sale s WHERE s.price = :price", Sale.class);
            query.setParameter("price", price);
            res = query.getResultList();
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
        return res;
    }

    public BufferedImage getFile(String fileName) {
        File file = new File(basePath + fileName);
        BufferedImage targetImg = null;
        try {
            targetImg = rescale(ImageIO.read(file));
        } catch (IOException ex) {
        }
        return targetImg;
    }

    public BufferedImage rescale(BufferedImage originalImage) {
        BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resizedImage.createGraphics();
        g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
        g.dispose();
        return resizedImage;
    }
}