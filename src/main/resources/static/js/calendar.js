/**
 * calendar.js — инициализация flatpickr с визуальным отображением занятых слотов.
 *
 * Экспортирует:
 *   initDatePickers(startSelector, endSelector, roomId) — для страниц поиска
 *   initBookingCalendar(startSelector, endSelector)     — для формы бронирования
 *   updateOccupiedSlots(slots)                          — вызывается из availability.js
 */

// Глобальные инстанции flatpickr для обновления занятых дат
let _fpStart = null;
let _fpEnd   = null;

// Занятые диапазоны (приходят от /api/rooms/{id}/available)
let _occupiedSlots = [];

/**
 * Инициализирует два date-picker'а с привязкой start ↔ end.
 * Используется на главной и на странице фильтра комнат.
 */
function initDatePickers(startSel, endSel, roomId) {
    const startEl = document.querySelector(startSel);
    const endEl   = document.querySelector(endSel);
    if (!startEl || !endEl) return;

    const commonConfig = {
        locale: 'ru',
        enableTime: true,
        time_24hr: true,
        dateFormat: 'Y-m-dTH:i',      // формат для передачи в Spring
        altInput: true,
        altFormat: 'd.m.Y H:i',        // формат для отображения пользователю
        minuteIncrement: 30,
        minDate: 'today',
        disableMobile: false,
    };

    _fpStart = flatpickr(startEl, {
        ...commonConfig,
        onClose(selectedDates) {
            if (selectedDates[0] && _fpEnd) {
                _fpEnd.set('minDate', selectedDates[0]);
            }
        }
    });

    _fpEnd = flatpickr(endEl, {
        ...commonConfig,
        onClose(selectedDates) {
            if (selectedDates[0] && _fpStart) {
                _fpStart.set('maxDate', selectedDates[0]);
            }
        }
    });
}

/**
 * Инициализирует calendar для формы бронирования.
 * Дополнительно подсвечивает занятые слоты (disable + CSS).
 */
function initBookingCalendar(startSel, endSel) {
    const startEl = document.querySelector(startSel);
    const endEl   = document.querySelector(endSel);
    if (!startEl || !endEl) return;

    const commonConfig = {
        enableTime: true,
        time_24hr: true,
        dateFormat: 'Y-m-dTH:i',
        minuteIncrement: 30,
        minDate: 'today',
        allowInput: false,
    };

    _fpStart = flatpickr(startEl, {
        ...commonConfig,
        onClose(selectedDates) {
            if (selectedDates[0]) {
                _fpEnd && _fpEnd.set('minDate', selectedDates[0]);
            }
        }
    });

    _fpEnd = flatpickr(endEl, {
        ...commonConfig,
        onClose(selectedDates) {
            if (selectedDates[0]) {
                _fpStart && _fpStart.set('maxDate', selectedDates[0]);
            }
        }
    });
}

/**
 * Обновляет список занятых слотов и перерисовывает календарь.
 * Вызывается из availability.js после получения ответа от сервера.
 *
 * @param {Array<{start: string, end: string}>} slots
 */
function updateOccupiedSlots(slots) {
    _occupiedSlots = slots || [];

    [_fpStart, _fpEnd].forEach(fp => {
        if (fp) fp.set('disable', [(date) => _occupiedSlots.some(s =>
            date >= new Date(s.start) && date < new Date(s.end)
        )]);
    });
}
