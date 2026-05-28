/* ─── site.js – HealthTrack ─────────────────────────────────────────────
   Fonctions utilitaires globales du site.
   Le thème clair/sombre et l'initialisation AOS sont dans layout.html.
   ──────────────────────────────────────────────────────────────────────── */

'use strict';

/* ─── Confirmation avant suppression ─────────────────────────────────── */
document.addEventListener('DOMContentLoaded', function () {

    /* Formulaires de suppression nécessitant confirmation */
    document.querySelectorAll('[data-confirm]').forEach(function (el) {
        el.addEventListener('submit', function (e) {
            var msg = el.getAttribute('data-confirm') || 'Êtes-vous sûr de vouloir effectuer cette action ?';
            if (!window.confirm(msg)) {
                e.preventDefault();
            }
        });
    });

    /* Boutons standalone nécessitant confirmation */
    document.querySelectorAll('[data-confirm-btn]').forEach(function (btn) {
        btn.addEventListener('click', function (e) {
            var msg = btn.getAttribute('data-confirm-btn') || 'Êtes-vous sûr ?';
            if (!window.confirm(msg)) {
                e.preventDefault();
                e.stopPropagation();
            }
        });
    });

    /* ─── Auto-dismiss des alertes après 5 s ─────────────────────────── */
    document.querySelectorAll('.alert.alert-success, .alert.alert-info').forEach(function (alert) {
        if (alert.querySelector('.btn-close')) {
            setTimeout(function () {
                var bsAlert = bootstrap && bootstrap.Alert ? new bootstrap.Alert(alert) : null;
                if (bsAlert) bsAlert.close();
                else alert.style.display = 'none';
            }, 5000);
        }
    });

    /* ─── Activer les tooltips Bootstrap ─────────────────────────────── */
    if (typeof bootstrap !== 'undefined' && bootstrap.Tooltip) {
        document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(function (el) {
            new bootstrap.Tooltip(el);
        });
    }

    /* ─── Activer les popovers Bootstrap ─────────────────────────────── */
    if (typeof bootstrap !== 'undefined' && bootstrap.Popover) {
        document.querySelectorAll('[data-bs-toggle="popover"]').forEach(function (el) {
            new bootstrap.Popover(el);
        });
    }

    /* ─── Indicateur de chargement sur les soumissions de formulaire ─── */
    document.querySelectorAll('form[data-loading]').forEach(function (form) {
        form.addEventListener('submit', function () {
            var btn = form.querySelector('[type="submit"]');
            if (btn) {
                btn.disabled = true;
                var originalText = btn.innerHTML;
                btn.innerHTML = '<span class="ht-loading me-2"></span>' + (btn.getAttribute('data-loading-text') || 'Chargement…');
                /* Rétablir après 10 s en cas d'erreur */
                setTimeout(function () {
                    btn.disabled = false;
                    btn.innerHTML = originalText;
                }, 10000);
            }
        });
    });
});

/* ─── Utilitaire : formater une date ISO en français ─────────────────── */
function formatDateFr(isoString) {
    if (!isoString) return '';
    var d = new Date(isoString);
    return d.toLocaleDateString('fr-FR', { day: '2-digit', month: '2-digit', year: 'numeric' });
}

/* ─── Utilitaire : IMC automatique ───────────────────────────────────── */
function calculateIMC(tailleInput, poidsInput, imcOutput) {
    var t = parseFloat(tailleInput.value);
    var p = parseFloat(poidsInput.value);
    if (t > 0 && p > 0) {
        var tM = t / 100;
        imcOutput.value = (p / (tM * tM)).toFixed(2);
    }
}

/* Activer le calcul IMC automatique sur le formulaire dossier ─────────── */
document.addEventListener('DOMContentLoaded', function () {
    var tailleInput = document.getElementById('taille');
    var poidsInput  = document.getElementById('poids');
    var imcInput    = document.getElementById('imc');
    if (tailleInput && poidsInput && imcInput) {
        [tailleInput, poidsInput].forEach(function (input) {
            input.addEventListener('input', function () {
                calculateIMC(tailleInput, poidsInput, imcInput);
            });
        });
    }
});
