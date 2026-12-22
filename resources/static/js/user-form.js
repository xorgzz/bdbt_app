(function () {
    'use strict';

    function formatPhoneValue(raw) {
        const cleaned = raw.replace(/[^\d+]/g, '');
        const hasPlus = cleaned.startsWith('+');
        let digits = cleaned.replace(/\+/g, '');

        const maxDigits = hasPlus ? 12 : 13;
        if (digits.length > maxDigits) {
            digits = digits.slice(0, maxDigits);
        }

        const groups = [];
        for (let i = digits.length; i > 0; i -= 3) {
            groups.unshift(digits.slice(Math.max(0, i - 3), i));
        }
        const grouped = groups.join(' ');
        return hasPlus ? '+' + grouped : grouped;
    }

    function validatePhoneInput(input) {
        const normalized = input.value.replace(/\s+/g, '');
        if (!normalized) {
            input.setCustomValidity('');
            return;
        }
        const valid = /^(?:\+[0-9]{9,12}|[0-9]{9,13})$/.test(normalized);
        input.setCustomValidity(
            valid ? '' : 'Podaj numer telefonu: 9–13 znaków, wyłącznie cyfry lub + na początku (np. +48 123 456 789).'
        );
    }

    function setupPhoneField(input) {
        // Format pre-filled values (e.g. from DB on edit page)
        if (input.value) {
            input.value = formatPhoneValue(input.value);
            validatePhoneInput(input);
        }

        input.addEventListener('input', function () {
            const wasAtEnd = input.selectionStart === input.value.length;
            const formatted = formatPhoneValue(input.value);
            if (input.value !== formatted) {
                input.value = formatted;
                if (wasAtEnd) {
                    const pos = formatted.length;
                    input.setSelectionRange(pos, pos);
                }
            }
            validatePhoneInput(input);
        });

        input.addEventListener('blur', function () {
            validatePhoneInput(input);
        });
    }

    function setupEmailField(input) {
        const emailRegex = /^[^@\s]+@[^@\s]+\.[^@\s]{2,}$/;
        function validate() {
            const value = input.value.trim();
            if (!value) {
                input.setCustomValidity('');
                return;
            }
            input.setCustomValidity(
                emailRegex.test(value) ? '' : 'Podaj adres e-mail w formacie nazwa@domena (np. jan@domena.pl).'
            );
        }
        input.addEventListener('input', validate);
        input.addEventListener('blur', validate);
        if (input.value) {
            validate();
        }
    }

    function setupUsernameField(input) {
        const usernameRegex = /^[\p{L}0-9._-]{3,30}$/u;
        function validate() {
            const value = input.value.trim();
            if (!value) {
                input.setCustomValidity('');
                return;
            }
            input.setCustomValidity(
                usernameRegex.test(value)
                    ? ''
                    : 'Login musi mieć 3–30 znaków (litery, cyfry, kropka, podkreślenie lub myślnik).'
            );
        }
        input.addEventListener('input', validate);
        input.addEventListener('blur', validate);
        if (input.value) {
            validate();
        }
    }

    document.querySelectorAll('input[data-phone-format]').forEach(setupPhoneField);
    document.querySelectorAll('input[data-email-check]').forEach(setupEmailField);
    document.querySelectorAll('input[data-username-check]').forEach(setupUsernameField);
})();
