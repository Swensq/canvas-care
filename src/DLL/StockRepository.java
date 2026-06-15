package DLL;

import BLL.AmazonStock;
import BLL.PrepStock;

public interface StockRepository {

    PrepStock findPrepByProductId(int productId);

    AmazonStock findAmazonByProductId(int productId);

    void upsertPrep(PrepStock stock);

    void upsertAmazon(AmazonStock stock);
}
