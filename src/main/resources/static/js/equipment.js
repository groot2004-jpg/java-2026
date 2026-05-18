/**
 * equipment.js — динамическое добавление оборудования в форму бронирования.
 *
 * Что делает:
 *   1. По клику "Добавить оборудование" клонирует <template> и вставляет в список
 *   2. Кнопка удаления убирает строку из DOM
 *   3. Следит за дублями — одно оборудование нельзя выбрать дважды
 *   4. Лимит — не более 5 позиций
 */

function initEquipment() {
    const addBtn   = document.getElementById('addEquipmentBtn');
    const list     = document.getElementById('equipmentList');
    const template = document.getElementById('equipmentRowTemplate');

    if (!addBtn || !list || !template) return;

    const MAX_ITEMS = 5;
    let equipmentOptions = [];

    fetch('/api/equipment')
        .then(r => r.json())
        .then(data => { equipmentOptions = data; })
        .catch(() => {});

    addBtn.addEventListener('click', () => {
        if (list.querySelectorAll('.equipment-row').length >= MAX_ITEMS) {
            showLimitWarning();
            return;
        }
        addRow();
    });

    function addRow() {
        const clone  = template.content.cloneNode(true);
        const row    = clone.querySelector('.equipment-row');
        const select = row.querySelector('.equipment-select');
        equipmentOptions.forEach(eq => {
            select.appendChild(new Option(`${eq.name} (${eq.type})`, eq.id));
        });

        // Кнопка удаления строки
        row.querySelector('.remove-equipment').addEventListener('click', () => {
            row.remove();
            updateAddButtonState();
            clearLimitWarning();
        });

        // При смене значения — проверяем дубли
        row.querySelector('.equipment-select').addEventListener('change', function () {
            if (isDuplicate(this)) {
                this.classList.add('is-invalid');
                showDuplicateHint(this);
            } else {
                this.classList.remove('is-invalid');
                clearDuplicateHint(this);
            }
        });

        list.appendChild(clone);
        updateAddButtonState();
    }

    /** Проверяет, выбрано ли то же оборудование в другой строке */
    function isDuplicate(select) {
        const val = select.value;
        if (!val) return false;
        const allSelects = list.querySelectorAll('.equipment-select');
        let count = 0;
        allSelects.forEach(s => { if (s.value === val) count++; });
        return count > 1;
    }

    function showDuplicateHint(select) {
        let hint = select.parentElement.querySelector('.duplicate-hint');
        if (!hint) {
            hint = document.createElement('div');
            hint.className = 'invalid-feedback duplicate-hint';
            hint.textContent = 'Это оборудование уже добавлено';
            select.parentElement.appendChild(hint);
        }
    }

    function clearDuplicateHint(select) {
        const hint = select.parentElement.querySelector('.duplicate-hint');
        if (hint) hint.remove();
    }

    function updateAddButtonState() {
        const count = list.querySelectorAll('.equipment-row').length;
        addBtn.disabled = count >= MAX_ITEMS;
        addBtn.title = count >= MAX_ITEMS ? `Максимум ${MAX_ITEMS} позиций` : '';
    }

    function showLimitWarning() {
        let warn = document.getElementById('equipmentLimitWarn');
        if (!warn) {
            warn = document.createElement('div');
            warn.id = 'equipmentLimitWarn';
            warn.className = 'alert alert-warning alert-sm py-1 px-2 mt-2 small';
            warn.innerHTML = `<i class="bi bi-exclamation-triangle me-1"></i>Максимум ${MAX_ITEMS} позиций`;
            list.parentElement.appendChild(warn);
            setTimeout(() => warn.remove(), 3000);
        }
    }

    function clearLimitWarning() {
        const warn = document.getElementById('equipmentLimitWarn');
        if (warn) warn.remove();
    }
}
