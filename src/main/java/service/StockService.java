package service;

import dao.AlertDAO;
import dao.ProductDAO;
import dao.StockDAO;

import java.util.ArrayList;
import java.util.List;

import model.Alert;
import model.AmazonStock;
import model.PrepStock;
import model.Product;
public class StockService {

    private final StockDAO stockDAO;
    private final ProductDAO productDAO;
    private final AlertDAO alertDAO;

    public StockService(StockDAO stockDAO,
                        ProductDAO productDAO,
                        AlertDAO alertDAO) {
        this.stockDAO = stockDAO;
        this.productDAO = productDAO;
        this.alertDAO = alertDAO;
    }

    public int consolidated(int productId) {
        PrepStock prep = stockDAO.findPrepByProductId(productId);
        AmazonStock amz = stockDAO.findAmazonByProductId(productId);
        int total = 0;
        if (prep != null) total += prep.getQuantity();
        if (amz  != null) total += amz.total();
        return total;
    }

    public PrepStock getPrep(int productId) {
        return stockDAO.findPrepByProductId(productId);
    }

    public AmazonStock getAmazon(int productId) {
        return stockDAO.findAmazonByProductId(productId);
    }

    public void savePrep(int productId, int quantity) {
        PrepStock s = new PrepStock();
        s.setProductId(productId);
        s.setQuantity(quantity);
        stockDAO.upsertPrep(s);
    }

    public void saveAmazon(int productId, int fbaQty, int fbmQty) {
        AmazonStock s = new AmazonStock();
        s.setProductId(productId);
        s.setFbaQty(fbaQty);
        s.setFbmQty(fbmQty);
        stockDAO.upsertAmazon(s);
    }

    public List<Alert> evaluateAlerts() {
        List<Alert> created = new ArrayList<>();
        for (Product p : productDAO.findAll()) {
            if (!p.isCritical()) {
                continue;
            }
            int total = consolidated(p.getId());
            if (total < p.getMinStock()) {
                Alert a = new Alert();
                a.setProductId(p.getId());
                a.setReason("LOW_STOCK");
                a.setConsolidatedStock(total);
                a.setAddressed(false);
                alertDAO.create(a);
                created.add(a);
            }
        }
        return created;
    }

    public List<Alert> openAlerts() {
        return alertDAO.findOpen();
    }

    public void closeAlert(int alertId) {
        alertDAO.markAddressed(alertId);
    }
}
