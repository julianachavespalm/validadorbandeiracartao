import { CartaoBandeiras } from './cartaoBandeiras.js';
import Validador from './Validador.js';
import LuhnService from './LuhnService.js';
import HeartbeatService from './HeartbeatService.js';

export default class GerenciadorEstado {

    constructor(ui) {
        this.ui = ui;
        this.conectadoAoBackend = false;

        const validarBtn = document.getElementById('validarBtn');
        const limparBtn = document.getElementById('limparBtn');

        if (validarBtn) validarBtn.addEventListener('click', this.validarCartao.bind(this));
        if (limparBtn) limparBtn.addEventListener('click', this.limpar.bind(this));

        this._iniciarVerificacaoDualMode();
    }

    async _iniciarVerificacaoDualMode() {
        const status = await HeartbeatService.verificarConexao();
        this.conectadoAoBackend = status.conectado;
        this._atualizarSeloDualMode(status);
    }

    _atualizarSeloDualMode(status) {
        const seloEl = document.getElementById('seloDualMode');
        if (!seloEl) return;

        if (status.conectado) {
            seloEl.className = 'selo-dualmode selo-dualmode--conectado';
            seloEl.innerHTML = `
                <div class="selo-dualmode__status">[●] Conectado: Backend Especialista Java 21 / Spring Boot 3 (Docker)</div>
                <div class="selo-dualmode__detalhe">Endpoint: http://localhost:8080/api/v1/cards/tokenize | Latência: ${status.latenciaMs}ms | Status: UP</div>
            `;
        } else {
            seloEl.className = 'selo-dualmode selo-dualmode--estatico';
            seloEl.innerHTML = `
                <div class="selo-dualmode__status">[○] Modo: Demonstração no Navegador (Motor Local JS)</div>
                <div class="selo-dualmode__detalhe">Para conectar ao Backend Especialista Java 21, execute no terminal: <code>docker compose up -d</code></div>
            `;
        }
    }

    async validarCartao(event) {
        let numero;
        if (this.ui && typeof this.ui.obterNumeroCartao === 'function') {
            numero = this.ui.obterNumeroCartao();
        } else {
            const el = document.getElementById('numeroCartao');
            numero = el ? el.value : '';
        }

        const limpo = String(numero).replace(/\D/g, '');

        if (!limpo || limpo.length === 0) {
            this._exibirResultado('Insira um número de cartão válido.');
            return;
        }

        const validacao = Validador.validar(limpo);
        const bandeira = validacao.bandeira || 'Bandeira desconhecida';

        // O elemento #resultado recebe estritamente a bandeira para manter conformidade com os testes automatizados
        this._exibirResultado(bandeira);

        // Atualização dos painéis detalhados de engenharia
        this._atualizarPainelTelemetria(limpo, validacao);
    }

    _exibirResultado(texto) {
        if (this.ui && typeof this.ui.mostrarResultado === 'function') {
            this.ui.mostrarResultado(texto);
        } else {
            const resultadoEl = document.getElementById('resultado');
            if (resultadoEl) resultadoEl.textContent = texto;
        }
    }

    async _atualizarPainelTelemetria(pan, validacao) {
        const painelLuhn = document.getElementById('telemetriaLuhn');
        const painelToken = document.getElementById('telemetriaToken');
        if (!painelLuhn && !painelToken) return;

        const luhn = LuhnService.calcular(pan);
        if (painelLuhn) {
            painelLuhn.innerHTML = `
                <div class="telemetria__item"><strong>Algoritmo de Luhn:</strong> ${luhn.valido ? 'VÁLIDO' : 'INVÁLIDO'}</div>
                <div class="telemetria__item"><strong>Soma Acumulada (Mod 10):</strong> ${luhn.soma} (Resto: ${luhn.soma % 10})</div>
                <div class="telemetria__item"><strong>Comprimento:</strong> ${pan.length} dígitos</div>
            `;
        }

        if (painelToken) {
            let tokenGerado = 'Simulação local: ' + crypto.randomUUID();
            let origem = 'Motor Local Navegador';

            if (this.conectadoAoBackend && validacao.valido && luhn.valido) {
                try {
                    const resp = await fetch('http://localhost:8080/api/v1/cards/tokenize', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({
                            holderName: 'JULIANA C PALM',
                            cardNumber: pan,
                            expirationMonth: 12,
                            expirationYear: 2029,
                            cvv: '123'
                        })
                    });
                    if (resp.ok) {
                        const dados = await resp.json();
                        tokenGerado = dados.cardToken;
                        origem = 'Backend Especialista Java 21 (Docker / Redis)';
                    }
                } catch (ignored) {}
            }

            const masked = pan.length >= 10
                ? pan.substring(0, 6) + ' ' + '*'.repeat(pan.length - 10) + ' ' + pan.substring(pan.length - 4)
                : '****';

            painelToken.innerHTML = `
                <div class="telemetria__item"><strong>Card Token (PCI-DSS):</strong> <code>${tokenGerado}</code></div>
                <div class="telemetria__item"><strong>PAN Mascarado:</strong> <code>${masked}</code></div>
                <div class="telemetria__item"><strong>Origem do Processamento:</strong> ${origem}</div>
            `;
        }
    }

    limpar() {
        if (this.ui && typeof this.ui.limparInput === 'function') {
            this.ui.limparInput();
        } else {
            const el = document.getElementById('numeroCartao');
            if (el) el.value = '';
        }

        this._exibirResultado('');

        const painelLuhn = document.getElementById('telemetriaLuhn');
        const painelToken = document.getElementById('telemetriaToken');
        if (painelLuhn) painelLuhn.innerHTML = '';
        if (painelToken) painelToken.innerHTML = '';
    }
}
