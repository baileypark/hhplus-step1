package io.hhplus.tdd.point;

import io.hhplus.tdd.database.UserPointTable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PointService {

    private final UserPointTable userPointTable;

    public PointService(UserPointTable userPointTable) {
        this.userPointTable = userPointTable;
    }

    public UserPoint find(long id) {
        return new UserPoint(id, 0, 0);
    }

    public List<PointHistory> history(long id) {
        return List.of();
    }

    public UserPoint charge(long id, long amount) {
        return userPointTable.insertOrUpdate(id, amount);
    }

    public UserPoint use(long id, long amount) {
        long currentPoint = userPointTable.selectById(id).point();
        long balancePoint = currentPoint - amount;
        return userPointTable.insertOrUpdate(id, balancePoint);
    }
}
