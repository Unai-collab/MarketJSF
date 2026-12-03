package domain;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.Date;

import javax.imageio.ImageIO;
import jakarta.persistence.*;

@SuppressWarnings("serial")
@Entity
public class Sale implements Serializable {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer saleNumber;
	private String title;
	private String description;
	private int status;
	private float price;
	private Date pubDate;
	private String fileName;

	@ManyToOne
	private Seller seller;

	public Sale() {
		super();
	}

	public Sale(String title, String description, int status, float price, Date pubDate, File file, Seller seller) {
		super();

		this.title = title;
		this.description = description;
		this.status = status;
		this.price = price;
		this.pubDate = pubDate;
		if (file != null) {
			this.fileName = file.getName();
			try {
				BufferedImage img1 = ImageIO.read(file);
				if (img1 != null) {
					String path = "src/main/resources/images/";
					File dir = new File(path);
					if (!dir.exists()) {
						dir.mkdirs();
					}
					File outputfile = new File(path + file.getName());
					ImageIO.write(img1, "png", outputfile);
				}
			} catch (IOException ex) {
				// System.out.println("Write error: " + ex.getMessage());
			}
		}

		this.seller = seller;
	}

	public Integer getSaleNumber() {
		return saleNumber;
	}

	public void setSaleNumber(Integer saleNumber) {
		this.saleNumber = saleNumber;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public float getPrice() {
		return price;
	}

	public void setPrice(float price) {
		this.price = price;
	}

	public Date getPublicationDate() {
		return pubDate;
	}

	public void setPublicationDate(Date publicationDate) {
		this.pubDate = publicationDate;
	}

	public Seller getSeller() {
		return seller;
	}

	public void setSeller(Seller seller) {
		this.seller = seller;
	}

	public String getFile() {
		return fileName;
	}

	public void setFile(String fileName) {
		this.fileName = fileName;
	}

	@Override
	public String toString() {
		return saleNumber + ";" + title + ";" + price;
	}
}