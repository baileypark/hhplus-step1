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
        return userPointTable.selectById(id);
    }

    public List<PointHistory> history(long id) {
        return List.of();
    }

    public UserPoint charge(long id, long amount) {
        return userPointTable.insertOrUpdate(id, amount);
    }

    public UserPoint use(long id, long amount) {
        long currentPoint = userPointTable.selectById(id).point();
        long balancePoint = (currentPoint - amount)<0?currentPoint:currentPoint - amount;
        // TODO: 성공실패에 대한 결과를 UserPoint가 아닌 결과로 리턴
        return userPointTable.insertOrUpdate(id, balancePoint);
    }
}
