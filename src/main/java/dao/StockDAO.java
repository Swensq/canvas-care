package dao;

import model.AmazonStock;
import model.PrepStock;

public interface StockDAO {

    PrepStock findPrepByProductId(int productId);

    AmazonStock findAmazonByProductId(int productId);

    void upsertPrep(PrepStock stock);

    void upsertAmazon(AmazonStock stock);
}
