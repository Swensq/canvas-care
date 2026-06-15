package BLL;

import DLL.AlertRepository;
import DLL.ProductRepository;
import DLL.StockRepository;

import java.util.ArrayList;
import java.util.List;

public class StockService {

    private final StockRepository stockRepository;
    private final ProductRepository productRepository;
    private final AlertRepository alertRepository;

    public StockService(StockRepository stockRepository,
                        ProductRepository productRepository,
                        AlertRepository alertRepository) {
        this.stockRepository = stockRepository;
        this.productRepository = productRepository;
        this.alertRepository = alertRepository;
    }

    public int consolidated(int productId) {
        PrepStock prep = stockRepository.findPrepByProductId(productId);
        AmazonStock amz = stockRepository.findAmazonByProductId(productId);
        int total = 0;
        if (prep != null) total += prep.getQuantity();
        if (amz  != null) total += amz.total();
        return total;
    }

    public PrepStock getPrep(int productId) {
        return stockRepository.findPrepByProductId(productId);
    }

    public AmazonStock getAmazon(int productId) {
        return stockRepository.findAmazonByProductId(productId);
    }

    public void savePrep(int productId, int quantity) {
        PrepStock s = new PrepStock();
        s.setProductId(productId);
        s.setQuantity(quantity);
        stockRepository.upsertPrep(s);
    }

    public void saveAmazon(int productId, int fbaQty, int fbmQty) {
        AmazonStock s = new AmazonStock();
        s.setProductId(productId);
        s.setFbaQty(fbaQty);
        s.setFbmQty(fbmQty);
        stockRepository.upsertAmazon(s);
    }

    public List<Alert> evaluateAlerts() {
        List<Alert> created = new ArrayList<>();
        for (Product p : productRepository.findAll()) {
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
                alertRepository.save(a);
                created.add(a);
            }
        }
        return created;
    }

    public List<Alert> openAlerts() {
        return alertRepository.findOpen();
    }

    public void closeAlert(int alertId) {
        alertRepository.markAddressed(alertId);
    }
}
