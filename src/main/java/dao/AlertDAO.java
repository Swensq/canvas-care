package dao;

import model.Alert;

import java.util.List;

public interface AlertDAO {

    void create(Alert alert);

    List<Alert> findOpen();

    void markAddressed(int alertId);
}
