import '@testing-library/jest-dom/vitest';
import { cleanup } from '@testing-library/react';
import { afterEach } from 'vitest';

// O jsdom ainda não implementa o <dialog> modal (usado pelo componente Modal).
// Este polyfill só abre/fecha o elemento, o bastante para testar o conteúdo da janela.
if (typeof HTMLDialogElement !== 'undefined') {
    if (!HTMLDialogElement.prototype.showModal) {
        HTMLDialogElement.prototype.showModal = function showModal() {
            this.setAttribute('open', '');
        };
    }

    if (!HTMLDialogElement.prototype.close) {
        HTMLDialogElement.prototype.close = function close() {
            this.removeAttribute('open');
            this.dispatchEvent(new Event('close'));
        };
    }
}

afterEach(() => {
    cleanup();
});