import { daysBetween, niceDay } from '../policy.js';
import { SITES } from '../sites.js';

export default function UpcomingReviews({ cards, today }) {

    // 복습 예정일까지 남은 날짜
    const dDay = (card) => daysBetween(today, card.nextReviewOn);

    // 날짜 범위별 문제 수
    const tomorrow = cards.filter(card => dDay(card) === 1).length;

    const within3Days = cards.filter(card =>
        dDay(card) >= 1 && dDay(card) <= 3
    ).length;

    const within7Days = cards.length;

    // 복습 예정일 기준으로 그룹화
    const grouped = {};

    cards.forEach(card => {
        const date = card.nextReviewOn;

        if (!grouped[date]) {
            grouped[date] = [];
        }

        grouped[date].push(card);
    });

    return (
        <section className="upcoming-section">

            <div className="upcoming-header">
                <h2>복습 예정 문제</h2>
                <span className="sub">향후 7일</span>
            </div>

            {/* 날짜별 복습 문제 수 */}
            <div className="upcoming-summary">

                <div className="upcoming-stat">
                    <span>내일</span>
                    <strong>{tomorrow}<small>문제</small></strong>
                </div>

                <div className="upcoming-stat">
                    <span>3일 이내</span>
                    <strong>{within3Days}<small>문제</small></strong>
                </div>

                <div className="upcoming-stat">
                    <span>7일 이내</span>
                    <strong>{within7Days}<small>문제</small></strong>
                </div>

            </div>

            {/* 복습 예정 문제가 없는 경우 */}
            {cards.length === 0 && (
                <div className="upcoming-empty">
                    <p>예정된 복습 문제가 없어요.</p>
                    <span className="sub">
            새로운 문제를 등록하고 복습을 시작해 보세요.
          </span>
                </div>
            )}

            {/* 날짜별 문제 목록 */}
            {Object.entries(grouped)
                .sort(([a], [b]) => a.localeCompare(b))
                .map(([date, problems]) => (

                    <div className="upcoming-group" key={date}>

                        <div className="upcoming-date">
                            <strong>{niceDay(date)}</strong>
                            <span className="sub">{problems.length}문제</span>
                        </div>

                        {problems.map(card => (

                            <a
                                className="upcoming-card"
                                key={card.id}
                                href={`#review-${card.id}`}
                            >

                                <div className="upcoming-card-top">

                                    <div>
                                        <strong>{card.title}</strong>
                                        <p className="sub">
                                            {[SITES[card.site], card.category]
                                                .filter(Boolean)
                                                .join(' · ')}
                                        </p>
                                    </div>

                                    <span className="upcoming-dday">
                    D-{dDay(card)}
                  </span>

                                </div>

                                <div className="upcoming-stage">
                                    {card.stage}차 복습 예정
                                </div>

                                {/* 복습 단계 표시 */}
                                <div className="upcoming-progress">
                                    {[1, 2, 3, 4, 5].map(stage => (
                                        <span
                                            key={stage}
                                            className={
                                                stage < card.stage
                                                    ? 'completed'
                                                    : stage === card.stage
                                                        ? 'current'
                                                        : ''
                                            }
                                        />
                                    ))}
                                </div>

                            </a>
                        ))}

                    </div>
                ))}

        </section>
    );
}