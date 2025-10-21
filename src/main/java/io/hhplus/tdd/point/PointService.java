package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PointService {

    private final UserPointTable userPointTable;
    private final PointHistoryTable pointHistoryTable;

    public PointService(UserPointTable userPointTable, PointHistoryTable pointHistoryTable) {
        this.userPointTable = userPointTable;
        this.pointHistoryTable = pointHistoryTable;
    }

    public UserPoint find(long id) {
        return userPointTable.selectById(id);
    }

    public List<PointHistory> history(long id) {
        return pointHistoryTable.selectAllByUserId(id);
    }

    public UserPoint charge(long id, long amount) {
        pointHistoryTable.insert(id, amount, TransactionType.CHARGE, System.currentTimeMillis());
        return userPointTable.insertOrUpdate(id, amount);
    }

    public UserPoint use(long id, long amount) {
        long currentPoint = userPointTable.selectById(id).point();
        long balancePoint = 0;
        if ((currentPoint - amount)<0) {
            // TODO: 성공실패에 대한 결과를 UserPoint가 아닌 결과로 리턴
            balancePoint = currentPoint;
        } else {
            balancePoint = currentPoint - amount;
            pointHistoryTable.insert(id, amount, TransactionType.USE, System.currentTimeMillis());
        }
        return userPointTable.insertOrUpdate(id, balancePoint);
    }
}
