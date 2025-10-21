동시성 제어가 필요한 부분은 예상하기에
포인트 충전(charge)과 사용(use) 부분으로 예상

두 위치에 실행할 때, ReentrantLock을 대입하여
해당 처리가 진행되고 있을 땐

lock을 걸어 후발주자는 대기열에 넣고서
lock을 해지하면 대기열 순서대로 진행

하려고 했지만 ID별로 되지 않아서
ReentantLock을 ConcrrentHashMap에 담아서 처리

근데 UserPointTable이나 PointHistoryTable을 수정할 수 없네?

그럼 ConcrrentHashMap이 의미가 없어서 ReentantLock을 Mutex처럼 처리