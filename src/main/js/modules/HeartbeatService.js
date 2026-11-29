/**
 * Módulo: HeartbeatService
 * Executa verificação defensiva de integridade com tempo limite de 1,5 segundo
 * para transicionar entre o Estado 1 (Demonstração Estática) e o Estado 2 (Conectado ao Docker).
 */
export class HeartbeatService {

    static BACKEND_URL = 'http://localhost:8080/api/v1/cards/health-check';
    static TIMEOUT_MS = 1500;

    /**
     * Verifica disponibilidade do backend Java local.
     * @returns {Promise<{conectado: boolean, latenciaMs: number, detalhes: object|null}>}
     */
    static async verificarConexao() {
        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), this.TIMEOUT_MS);
        const inicio = performance.now();

        try {
            const resposta = await fetch(this.BACKEND_URL, {
                method: 'GET',
                signal: controller.signal,
                headers: { 'Accept': 'application/json' }
            });
            clearTimeout(timeoutId);

            if (resposta.ok) {
                const dados = await resposta.json();
                const latenciaMs = Math.round(performance.now() - inicio);
                return { conectado: true, latenciaMs, detalhes: dados };
            }
        } catch (ignored) {
            // Falha de rede ou timeout: degradação graciosa para modo local
        } finally {
            clearTimeout(timeoutId);
        }

        return { conectado: false, latenciaMs: 0, detalhes: null };
    }
}

export default HeartbeatService;
