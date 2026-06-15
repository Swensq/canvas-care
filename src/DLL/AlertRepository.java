package DLL;

import BLL.Alert;

import java.util.List;

public interface AlertRepository {

    void save(Alert alert);

    List<Alert> findOpen();

    void markAddressed(int alertId);
}
