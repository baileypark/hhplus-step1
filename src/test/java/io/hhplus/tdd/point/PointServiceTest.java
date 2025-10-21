package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class PointServiceTest {

    /**
     * PATCH  /point/{id}/charge : 포인트를 충전한다.
     * 1번 아이디에 30포인트와 20포인트를 충전해서, userPointTable의 1번 아이디의 포인트와 50포인트를 비교
     * + 기존 값을 가져와서 더하는 코드 추가
     * 지금 생각해보니, 위의 내용은 충전보다는 조회에 가까운 것 같음
     * 차라리 포인트를 비교하는 것보다 행위 자체가 이루어진 것을 확인하는 게 낫다고 보고 Verify를 썼는데
     * Mock이 아니라는 예외(NotAMockException)가 생김. 조금 더 공부해봐야 할 듯
     */
    @Test
    public void 포인트_충천() {
        // given
        UserPointTable userPointTable = new UserPointTable();
        PointHistoryTable pointHistoryTable = new PointHistoryTable();
        PointService pointService = new PointService(userPointTable, pointHistoryTable);
        long id = 1L;
        long changePoint = 30;
        long changePoint2 = 20;


        // when
        pointService.charge(id, changePoint);
        pointService.charge(id, changePoint2);

        // then
        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint + changePoint2);
        // verify(userPointTable, times(1)).selectById(id);
    }

    /**
     * PATCH /point/{id}/use : 포인트를 사용한다.
     * 1번 아이디에 10포인트를 충전해서, userPointTable의 1번 아이디의 포인트와 10포인트를 비교
     * 1번 아이디의 현재 포인트를 가져옴
     * 현재 포인트에서 5포인트만큼 제외하고 저장
     * 사용하고 남은 포인트가 올바른 값(현재 포인트에서 사용 포인트만큼 뺄셈)인지 비교
     */
    @Test
    public void 포인트_사용() {
        // given
        UserPointTable userPointTable = new UserPointTable();
        PointHistoryTable pointHistoryTable = new PointHistoryTable();
        PointService pointService = new PointService(userPointTable, pointHistoryTable);
        long id = 1L;
        long changePoint = 10;
        pointService.charge(id, changePoint);
        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint);

        // when
        long usePoint = 5;
        pointService.use(id, usePoint);

        // then
        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint - usePoint);
    }

    /**
     * 잔고가 부족할 경우, 포인트 사용은 실패하여야 합니다.
     * 1번 아이디에 10포인트를 충전해서, userPointTable의 1번 아이디의 포인트와 10포인트를 비교
     * 1번 아이디의 현재 포인트를 가져옴
     * 현재 포인트에서 15포인트만큼 사용
     * 사용하고 남은 포인트가 양수(isPositive)인지 확인
     */
    @Test
    public void 포인트_부족() {
        // given
        UserPointTable userPointTable = new UserPointTable();
        PointHistoryTable pointHistoryTable = new PointHistoryTable();
        PointService pointService = new PointService(userPointTable, pointHistoryTable);
        long id = 1L;
        long changePoint = 10;
        pointService.charge(id, changePoint);

        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint);

        // when
        long usePoint = 15;
        pointService.use(id, usePoint);

        // then
        assertThat(userPointTable.selectById(id).point()).isPositive();
    }

    /**
     * GET /point/{id} : 포인트를 조회한다.
     * 1번 아이디에 20포인트를 충전해서, userPointTable의 1번 아이디의 포인트와 20포인트를 비교
     */
    @Test
    public void 포인트_조회() {
        // given
        UserPointTable userPointTable = new UserPointTable();
        PointHistoryTable pointHistoryTable = new PointHistoryTable();
        PointService pointService = new PointService(userPointTable, pointHistoryTable);
        long id = 1L;
        long changePoint = 20;
        pointService.charge(id, changePoint);
        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint);

        // when
        UserPoint userPoint = pointService.find(id);

        // then
        assertThat(userPoint).isEqualTo(userPointTable.selectById(id));
    }

    /**
     * GET /point/{id}/histories : 포인트 내역을 조회한다.
     * 1번 아이디에 10포인트를 충전해서, 5포인트만큼 사용
     * 기존 충전과 사용이 성공하면, 기록하는 코드 추가
     * PointHistory의 존재 유무(isNotEmpty)를 확인
     */
    @Test
    public void 포인트_내역_조회() {
        // given
        UserPointTable userPointTable = new UserPointTable();
        PointHistoryTable pointHistoryTable = new PointHistoryTable();
        PointService pointService = new PointService(userPointTable, pointHistoryTable);
        long id = 1L;
        long changePoint = 10;
        pointService.charge(id, changePoint);
        assertThat(userPointTable.selectById(id).point()).isEqualTo(changePoint);
        long usePoint = 5;
        pointService.use(id, usePoint);
        assertThat(userPointTable.selectById(id).point()).isPositive();

        // when
        List<PointHistory> history = pointService.history(id);

        // then
        assertThat(history).isNotEmpty();
    }
}