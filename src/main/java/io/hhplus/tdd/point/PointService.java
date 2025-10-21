package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class PointService {

    private final UserPointTable userPointTable;
    private final PointHistoryTable pointHistoryTable;
    private final ReentrantLock lock = new ReentrantLock();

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
        lock.lock();
        try {
            pointHistoryTable.insert(id, amount, TransactionType.CHARGE, System.currentTimeMillis());
            long currentAmount = userPointTable.selectById(id).point();
            long balanceAmount = currentAmount + amount;
            return userPointTable.insertOrUpdate(id, balanceAmount);
        } finally {
            lock.unlock();
        }
    }

    public UserPoint use(long id, long amount) {
        lock.lock();
        try {
            long currentPoint = userPointTable.selectById(id).point();
            if (currentPoint < amount) {
                // TODO: 성공실패에 대한 결과를 UserPoint가 아닌 결과로 리턴
                return userPointTable.selectById(id);
            }
            long balancePoint = currentPoint - amount;
            pointHistoryTable.insert(id, amount, TransactionType.USE, System.currentTimeMillis());
            return userPointTable.insertOrUpdate(id, balancePoint);
        } finally {
            lock.unlock();
        }
    }
}
