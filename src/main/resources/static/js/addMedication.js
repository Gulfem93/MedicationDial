// "Yeni ilaç ekle" paneli (templates/fragments/medication/add-form.html)
// Form JavaScript olmadan da gönderilir; bu dosya sadece kullanımı kolaylaştırır.
(function () {
    const form = document.querySelector('.drawer__form');
    if (!form) return;

    // --- Doz: − / + butonları ---
    const doseInput = form.querySelector('input[name="doseAmount"]');
    form.querySelectorAll('.stepper__btn').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const current = parseInt(doseInput.value, 10) || 1;
            const next = Math.min(99, Math.max(1, current + Number(btn.dataset.step)));
            doseInput.value = next;
        });
    });

    // --- Doz birimi: seçilen forma göre "tablet", "kapsül", "damla"... ---
    const doseUnit = document.getElementById('doseUnit');
    function updateUnit() {
        const checked = form.querySelector('input[name="medicationForm"]:checked');
        if (checked && doseUnit) doseUnit.textContent = checked.dataset.unit;
    }

    // --- Saatler: ekle / sil ---
    const timesList = document.getElementById('timesList');
    const addTimeBtn = document.getElementById('addTime');
    const template = document.getElementById('timeChipTemplate');

    addTimeBtn.addEventListener('click', function () {
        const chip = template.content.firstElementChild.cloneNode(true);
        timesList.insertBefore(chip, addTimeBtn);
        chip.querySelector('input').focus();
        updateSummary();
    });

    timesList.addEventListener('click', function (e) {
        const removeBtn = e.target.closest('.timeChip__remove');
        if (!removeBtn) return;
        removeBtn.closest('.timeChip').remove();
        updateSummary();
    });

    // --- Sağ üstteki özet: "Her gün · günde 2 doz" ---
    const summary = document.getElementById('scheduleSummary');
    function updateSummary() {
        const schedule = form.querySelector('input[name="scheduleType"]:checked');
        if (!schedule || !summary) return;
        if (schedule.value === 'AS_NEEDED') {
            summary.textContent = schedule.dataset.label;
            return;
        }
        const count = Array.from(timesList.querySelectorAll('input[type="time"]'))
            .filter(function (i) { return i.value; }).length;
        summary.textContent = schedule.dataset.label + ' · günde ' + count + ' doz';
    }

    form.addEventListener('change', function () {
        updateUnit();
        updateSummary();
    });

    // --- Esc ile kapat ---
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') {
            const close = document.querySelector('.drawer__close');
            if (close) window.location.href = close.href;
        }
    });

    updateUnit();
    updateSummary();
    const firstInput = form.querySelector('input[name="medicationName"]');
    if (firstInput && !firstInput.value) firstInput.focus();
})();
