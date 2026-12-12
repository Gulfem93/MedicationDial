// "Now" kartı (pages/home.html):
//  - [data-live-clock]  : büyük saat. Sunucu ilk değeri yazar, burada her dakika başında güncellenir.
//  - .nowCard__info[data-window-start] : dozun onay aralığı ve kalan süre ("1 sa 45 dk kaldı").
// Saat dilimi sunucuyla aynı: Europe/Istanbul.
(function () {
    const clocks = document.querySelectorAll('[data-live-clock]');
    const doseCards = document.querySelectorAll('.nowCard__info[data-window-start]');
    if (!clocks.length && !doseCards.length) return;

    const format = new Intl.DateTimeFormat('tr-TR', {
        hour: '2-digit',
        minute: '2-digit',
        hour12: false,
        timeZone: 'Europe/Istanbul'
    });

    // "09:00" -> 540 (gün başından itibaren dakika)
    function toMinutes(hhmm) {
        const parts = hhmm.split(':');
        return Number(parts[0]) * 60 + Number(parts[1]);
    }

    // 540 -> "09:00"; aralık gece yarısını aşarsa günün sınırına kırpılır (DoseStatus.resolve ile aynı)
    function toHHMM(minutes) {
        const m = Math.min(Math.max(minutes, 0), 24 * 60 - 1);
        return String(Math.floor(m / 60)).padStart(2, '0') + ':' + String(m % 60).padStart(2, '0');
    }

    // 105 -> "1 sa 45 dk", 45 -> "45 dk"
    function duration(minutes) {
        const h = Math.floor(minutes / 60);
        const m = minutes % 60;
        if (h && m) return h + ' sa ' + m + ' dk';
        return h ? h + ' sa' : m + ' dk';
    }

    function updateDoseCard(card, nowText) {
        const target = card.querySelector('.nowCard__window');
        if (!target) return;

        // Aralık sunucuda hesaplanır (gün sınırına kırpılmış): data-window-start / data-window-end
        const start = toMinutes(card.dataset.windowStart);
        const end = toMinutes(card.dataset.windowEnd);
        const now = toMinutes(nowText);
        const range = 'Onay aralığı ' + toHHMM(start) + '–' + toHHMM(end);

        let rest;
        if (now < start) {
            rest = duration(start - now) + ' sonra açılır';
        } else if (now <= end) {
            rest = duration(end - now) + ' kaldı';
        } else {
            rest = 'aralık bitti';
        }
        target.textContent = range + ' · ' + rest;
    }

    function tick() {
        const text = format.format(new Date()); // "14:05"
        clocks.forEach(function (el) { el.textContent = text; });
        doseCards.forEach(function (card) { updateDoseCard(card, text); });
        // Bir sonraki dakikanın başında tekrar çalış
        setTimeout(tick, 60000 - (Date.now() % 60000) + 50);
    }

    tick();
})();
