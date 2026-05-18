/**
 * availability.js — AJAX проверка доступности комнаты.
 *
 * Что делает:
 *   1. Слушает изменения roomId, startTime, endTime
 *   2. Когда все три заполнены — отправляет GET /api/rooms/{id}/available?start=...&end=...
 *   3. Обновляет индикатор (#availabilityOk / #availabilityFail) без перезагрузки
 *   4. Блокирует кнопку Submit пока комната не подтверждена как свободная
 *
 * Зависимость от A: GET /api/rooms/{id}/available возвращает AvailabilityResponse:
 *   { available: boolean, message: string, occupiedSlots: [{start, end}] }
 */

function initAvailabilityCheck() {
    const roomSelect   = document.getElementById('roomSelect');
    const startInput   = document.getElementById('startTime');
    const endInput     = document.getElementById('endTime');
    const submitBtn    = document.getElementById('submitBookingBtn');
    const indicator    = document.getElementById('availabilityIndicator');
    const loadingEl    = document.getElementById('availabilityLoading');
    const okEl         = document.getElementById('availabilityOk');
    const failEl       = document.getElementById('availabilityFail');
    const msgEl        = document.getElementById('availabilityMsg');
    const totalCost    = document.getElementById('totalCost');
    const totalValue   = document.getElementById('totalCostValue');

    if (!roomSelect || !startInput || !endInput) return;

    let debounceTimer = null;

    function onInputChange() {
        clearTimeout(debounceTimer);
        // Сбрасываем кнопку при любом изменении — нужна новая проверка
        submitBtn.disabled = true;
        hideAll();

        const roomId = roomSelect.value;
        const start  = startInput.value;
        const end    = endInput.value;

        if (!roomId || !start || !end) return;

        // Debounce 500 мс — не дёргаем сервер при каждом символе
        debounceTimer = setTimeout(() => checkAvailability(roomId, start, end), 500);
    }

    function checkAvailability(roomId, start, end) {
        showLoading();

        // Конвертируем локальный datetime в ISO-8601 для Spring @DateTimeFormat
        const startISO = toIso(start);
        const endISO   = toIso(end);

        if (!startISO || !endISO) {
            hideAll();
            return;
        }

        if (new Date(startISO) >= new Date(endISO)) {
            showFail('Время начала должно быть раньше времени окончания');
            return;
        }

        const url = `/api/rooms/${roomId}/available?start=${encodeURIComponent(startISO)}&end=${encodeURIComponent(endISO)}`;

        $.ajax({
            url: url,
            method: 'GET',
            success: function (data) {
                if (data.available) {
                    showOk();
                    submitBtn.disabled = false;
                    calcTotalCost(start, end);
                    // Передаём занятые слоты в flatpickr (calendar.js)
                    if (data.occupiedSlots && window.updateOccupiedSlots) {
                        window.updateOccupiedSlots(data.occupiedSlots);
                    }
                } else {
                    showFail(data.message || 'Комната занята в выбранное время');
                }
            },
            error: function (xhr) {
                const msg = xhr.responseJSON?.message || 'Ошибка проверки доступности';
                showFail(msg);
            }
        });
    }

    /** Считает итоговую стоимость и показывает в боковой панели */
    function calcTotalCost(start, end) {
        if (!totalCost || !totalValue) return;
        const config  = document.getElementById('jsConfig');
        if (!config) return;
        const price   = parseFloat(config.dataset.price || 0);
        const hours   = (new Date(toIso(end)) - new Date(toIso(start))) / 3600000;
        if (hours > 0 && price > 0) {
            totalValue.textContent = Math.round(price * hours).toLocaleString('ru-RU') + ' ₽';
            totalCost.classList.remove('d-none');
        }
    }

    // ---- Утилиты отображения ----

    function hideAll() {
        indicator.classList.add('d-none');
        [loadingEl, okEl, failEl].forEach(el => el.classList.add('d-none'));
        if (totalCost) totalCost.classList.add('d-none');
    }

    function showLoading() {
        indicator.classList.remove('d-none');
        loadingEl.classList.remove('d-none');
        okEl.classList.add('d-none');
        failEl.classList.add('d-none');
    }

    function showOk() {
        loadingEl.classList.add('d-none');
        failEl.classList.add('d-none');
        okEl.classList.remove('d-none');
    }

    function showFail(message) {
        loadingEl.classList.add('d-none');
        okEl.classList.add('d-none');
        failEl.classList.remove('d-none');
        if (msgEl) msgEl.textContent = message || '';
    }

    /**
     * Конвертирует строку из flatpickr ("dd.MM.yyyy HH:mm") в ISO-8601.
     * Формат flatpickr настроен в calendar.js.
     */
    function toIso(str) {
        if (!str) return null;
        // flatpickr возвращает "2024-06-15T10:00" при enableTime + altInput: false
        // или "15.06.2024 10:00" при altFormat — нормализуем оба варианта
        if (/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}/.test(str)) return str;
        const m = str.match(/(\d{2})\.(\d{2})\.(\d{4})\s+(\d{2}):(\d{2})/);
        if (m) return `${m[3]}-${m[2]}-${m[1]}T${m[4]}:${m[5]}`;
        return str;
    }

    // Вешаем обработчики
    roomSelect.addEventListener('change', onInputChange);
    startInput.addEventListener('change', onInputChange);
    endInput.addEventListener('change', onInputChange);
    // flatpickr тоже вызывает 'change', но на всякий случай слушаем input
    startInput.addEventListener('input', onInputChange);
    endInput.addEventListener('input', onInputChange);
}
