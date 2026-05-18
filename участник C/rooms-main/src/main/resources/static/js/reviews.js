/**
 * reviews.js — REST API клиент для отзывов.
 *
 * Что делает:
 *   1. loadReviews(roomId) — GET /api/reviews/room/{id}, рендерит карточки
 *   2. Форма отзыва — POST /api/reviews через fetch
 *   3. Интерактивные звёзды для выбора рейтинга
 *   4. После успешной отправки обновляет список без перезагрузки
 *
 * Зависимость от B: участник B реализует оба endpoint и логирует через SLF4J.
 */

/** Загружает и рендерит отзывы для комнаты */
function loadReviews(roomId) {
    const container  = document.getElementById('reviewsContainer');
    const countBadge = document.getElementById('reviewCount');
    if (!container) return;

    fetch(`/api/reviews/room/${roomId}`)
        .then(res => {
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            return res.json();
        })
        .then(reviews => {
            countBadge && (countBadge.textContent = reviews.length);

            if (reviews.length === 0) {
                container.innerHTML = `
                    <div class="text-center py-3 text-muted">
                        <i class="bi bi-chat-square-text fs-3 d-block mb-2"></i>
                        Отзывов пока нет. Будьте первым!
                    </div>`;
                return;
            }

            container.innerHTML = reviews.map(r => renderReviewCard(r)).join('');
        })
        .catch(err => {
            console.error('Ошибка загрузки отзывов:', err);
            container.innerHTML = `
                <div class="alert alert-warning small">
                    <i class="bi bi-exclamation-triangle me-1"></i>
                    Не удалось загрузить отзывы. Попробуйте позже.
                </div>`;
        });
}

/** Возвращает HTML карточки одного отзыва */
function renderReviewCard(review) {
    const stars = renderStars(review.rating);
    const date  = review.createdAt
        ? new Date(review.createdAt).toLocaleDateString('ru-RU', {day: '2-digit', month: 'long', year: 'numeric'})
        : '';

    return `
        <div class="review-card border-bottom pb-3 mb-3">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <span class="fw-semibold">${escapeHtml(review.username || 'Аноним')}</span>
                    <span class="text-muted small ms-2">${date}</span>
                </div>
                <div class="star-display">${stars}</div>
            </div>
            <p class="mb-0 mt-1 text-secondary">${escapeHtml(review.comment || '')}</p>
        </div>`;
}

/** Рендерит звёзды по рейтингу (1-5) */
function renderStars(rating) {
    let html = '';
    for (let i = 1; i <= 5; i++) {
        html += `<i class="bi ${i <= rating ? 'bi-star-fill text-warning' : 'bi-star text-muted'}"></i>`;
    }
    return html;
}

/** Инициализирует интерактивные звёзды и обработчик формы отзыва */
document.addEventListener('DOMContentLoaded', () => {
    initStarRating();
    initReviewForm();
});

function initStarRating() {
    const stars     = document.querySelectorAll('.star-icon');
    const ratingInput = document.getElementById('reviewRating');
    if (!stars.length || !ratingInput) return;

    stars.forEach(star => {
        star.addEventListener('mouseover', () => highlightStars(star.dataset.value));
        star.addEventListener('mouseout',  () => highlightStars(ratingInput.value || 0));
        star.addEventListener('click', () => {
            ratingInput.value = star.dataset.value;
            highlightStars(star.dataset.value);
        });
    });

    function highlightStars(upTo) {
        stars.forEach(s => {
            const filled = parseInt(s.dataset.value) <= parseInt(upTo);
            s.className = filled ? 'bi bi-star-fill text-warning star-icon' : 'bi bi-star text-muted star-icon';
        });
    }
}

function initReviewForm() {
    const form      = document.getElementById('reviewForm');
    const submitBtn = document.getElementById('reviewSubmitBtn');
    const msgEl     = document.getElementById('reviewFormMsg');
    if (!form) return;

    form.addEventListener('submit', e => {
        e.preventDefault();

        const roomId  = document.getElementById('reviewRoomId')?.value;
        const rating  = document.getElementById('reviewRating')?.value;
        const comment = document.getElementById('reviewComment')?.value?.trim();

        // Клиентская валидация
        if (!rating || rating < 1) {
            showFormMsg('Выберите оценку', 'danger');
            return;
        }
        if (!comment) {
            showFormMsg('Напишите комментарий', 'danger');
            return;
        }

        submitBtn.disabled = true;
        submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Отправка...';

        const payload = { roomId: parseInt(roomId), rating: parseInt(rating), comment };

        // POST /api/reviews — участник B реализует endpoint
        fetch('/api/reviews', {
            method:  'POST',
            headers: { 'Content-Type': 'application/json' },
            body:    JSON.stringify(payload)
        })
            .then(res => {
                if (!res.ok) throw new Error(`HTTP ${res.status}`);
                return res.json();
            })
            .then(saved => {
                showFormMsg('Отзыв успешно добавлен!', 'success');
                form.reset();
                document.getElementById('reviewRating').value = '';
                document.querySelectorAll('.star-icon').forEach(s => {
                    s.className = 'bi bi-star text-muted star-icon';
                });
                // Добавляем новый отзыв в начало списка без перезагрузки
                const container = document.getElementById('reviewsContainer');
                if (container) {
                    container.insertAdjacentHTML('afterbegin', renderReviewCard(saved));
                    const badge = document.getElementById('reviewCount');
                    if (badge) badge.textContent = parseInt(badge.textContent || 0) + 1;
                }
            })
            .catch(() => {
                showFormMsg('Не удалось отправить отзыв. Попробуйте позже.', 'danger');
            })
            .finally(() => {
                submitBtn.disabled = false;
                submitBtn.innerHTML = '<i class="bi bi-send me-1"></i>Отправить отзыв';
            });
    });

    function showFormMsg(text, type) {
        msgEl.innerHTML = `<div class="alert alert-${type} py-2 small">${text}</div>`;
        setTimeout(() => msgEl.innerHTML = '', 5000);
    }
}

/** Заглушка для пересчёта цены в валюту — участник B реализует endpoint */
function loadCurrencyRates(pricePerHour) {
    const el = document.getElementById('currencyConvert');
    if (!el) return;

    // STUB: B реализует /api/currency?amount=... через OkHttp/RestTemplate
    // Пока показываем статичные данные
    setTimeout(() => {
        el.innerHTML = `≈ ${(pricePerHour / 90).toFixed(0)} USD &nbsp;|&nbsp; ${(pricePerHour / 98).toFixed(0)} EUR
                        <span class="d-block" style="font-size:10px">Курс: заглушка — B подключит API валют</span>`;
    }, 800);
}

/** Экранирование HTML для защиты от XSS */
function escapeHtml(str) {
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}
