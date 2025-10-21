package io.hhplus.tdd.point;

import io.hhplus.tdd.database.UserPointTable;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PointServiceTest {

    /**
     * PATCH  /point/{id}/charge : 포인트를 충전한다.
     */
    @Test
    public void 포인트_충천() {
        UserPointTable userPointTable = new UserPointTable();
        PointService pointService = new PointService(userPointTable);
        long id = 1L;
        long changePoint = 10;
        pointService.charge(id, changePoint);

        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint);
    }

    /**
     * PATCH /point/{id}/use : 포인트를 사용한다.
     */
    @Test
    public void 포인트_사용() {
        UserPointTable userPointTable = new UserPointTable();
        PointService pointService = new PointService(userPointTable);
        long id = 1L;
        long changePoint = 10;
        pointService.charge(id, changePoint);

        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint);

        long usePoint = 5;
        pointService.use(id, usePoint);
        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint - usePoint);
    }

    /**
     * 잔고가 부족할 경우, 포인트 사용은 실패하여야 합니다.
     */
    @Test
    public void 포인트_부족() {
        UserPointTable userPointTable = new UserPointTable();
        PointService pointService = new PointService(userPointTable);
        long id = 1L;
        long changePoint = 10;
        pointService.charge(id, changePoint);

        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint);

        long usePoint = 15;
        pointService.use(id, usePoint);
        assertThat(userPointTable.selectById(id).point()).isPositive();
    }

    /**
     * GET /point/{id} : 포인트를 조회한다.
     */
    @Test
    public void 포인트_조회() {
    }

    /**
     * GET /point/{id}/histories : 포인트 내역을 조회한다.
     */
    @Test
    public void 포인트_내역_조회() {
    }
}
