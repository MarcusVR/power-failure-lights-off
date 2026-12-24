/*
 * Power Failure Lights OFF v1.4.1-beta
 * Developer: Marcus Vinícius Rocha da Silva
 * Copyright (c) 2026 Marcus Vinícius Rocha da Silva
 * SPDX-License-Identifier: MIT
 * Experimental: validate powerRecovery subscription on C-8 Pro 2.5.3.158.
 */
definition(
    name: "Power Failure Lights OFF",
    namespace: "marcusvrocha",
    author: "Marcus Vinícius Rocha da Silva",
    description: "Turn selected switches OFF after powerRecovery, with optional indicator corroboration",
    category: "Convenience",
    menu: "Automations",
    iconUrl: "", iconX2Url: "",
    importUrl: "https://raw.githubusercontent.com/MarcusVR/power-failure-lights-off/main/apps/PowerFailureLightsOff.groovy",
    documentationLink: "https://github.com/MarcusVR/power-failure-lights-off/blob/main/README.md",
    singleThreaded: true
)
preferences { page(name: "mainPage") }
String loc(String en, String pt) { settings.appLanguage == 'pt-BR' ? pt : en }
def mainPage() {
    dynamicPage(name: 'mainPage', title: 'Power Failure Lights OFF v1.4.1-beta', install: true, uninstall: true) {
        section('Language / Idioma') {
            input 'appLanguage', 'enum', title: 'Language / Idioma', options: ['en-US':'English (United States)', 'pt-BR':'Português (Brasil)'], defaultValue: 'en-US', required: true, submitOnChange: true
        }
        section(loc('Devices to turn OFF','Dispositivos para desligar')) {
            input 'targetDevices', 'capability.switch', title: loc('Bulbs, switches, plugs, LED controllers and other switches','Lâmpadas, interruptores, tomadas, controladores LED e outros switches'), multiple: true, required: true
            paragraph loc('Only select devices safe to turn off.','Selecione somente dispositivos que possam ser desligados com segurança.')
        }
        section(loc('Timing and retries','Temporização e reenvios')) {
            input 'initialDelay', 'number', title: loc('Initial delay (seconds)','Atraso inicial (segundos)'), defaultValue: 45, range: '1..3600', required: true
            input 'verifyDelay', 'number', title: loc('Verification interval','Intervalo de reverificação'), defaultValue: 30, range: '1..3600', required: true
            input 'verifyUnit', 'enum', title: loc('Interval unit','Unidade do intervalo'), options: ['seconds':loc('Seconds','Segundos'), 'minutes':loc('Minutes','Minutos')], defaultValue: 'seconds', required: true
            input 'maxRetries', 'number', title: loc('Maximum OFF retries','Máximo de reenvios OFF'), defaultValue: 3, range: '0..10', required: true
        }
        section(loc('Optional indicator confirmation','Confirmação opcional por indicadores')) {
            input 'confirmationMode', 'enum', title: loc('Confirmation policy','Política de confirmação'), options: ['disabled':loc('Disabled','Desabilitada'), 'window':loc('Require inside window; bypass outside','Exigir no horário; dispensar fora'), 'always':loc('Always require','Exigir sempre'), 'windowOnly':loc('Only operate inside window','Operar apenas no horário')], defaultValue: 'disabled', required: true
            input 'indicatorDevices', 'capability.switch', title: loc('Indicator lights','Luzes indicadoras'), multiple: true, required: false
            input 'windowStart', 'time', title: loc('Window start','Início do período'), required: false
            input 'windowEnd', 'time', title: loc('Window end','Fim do período'), required: false
            input 'minimumOn', 'number', title: loc('Minimum qualifying indicators','Mínimo de indicadores válidos'), defaultValue: 1, range: '1..100', required: true
            input 'indicatorSettle', 'number', title: loc('Wait after refresh (seconds)','Espera após refresh (segundos)'), defaultValue: 5, range: '1..120', required: true
            input 'confirmationEvidence', 'enum', title: loc('Evidence rule','Critério de evidência'), options: ['current':loc('Currently ON','Atualmente ON'), 'transition':loc('OFF before and new ON event after','OFF antes e novo evento ON depois')], defaultValue: 'current', required: true
            paragraph loc('Transition mode may miss a real outage if a driver does not report a fresh ON event.','O modo de transição pode não detectar uma queda real se o driver não informar novo evento ON.')
        }
        section(loc('Safety, updates and diagnostics','Segurança, atualizações e diagnóstico')) {
            input 'cooldownSeconds', 'number', title: loc('Cooldown after cycle (seconds)','Bloqueio após ciclo (segundos)'), defaultValue: 300, range: '0..86400', required: true
            input 'dryRun', 'bool', title: loc('Dry run: do not send OFF','Modo de teste: não enviar OFF'), defaultValue: true
            input 'enableLogging', 'bool', title: loc('Detailed logging','Logs detalhados'), defaultValue: true
            paragraph loc('Updates: use Apps Code > Import or Hubitat Package Manager. This app never executes remote code.','Atualizações: use Apps Code > Import ou Hubitat Package Manager. Este app não executa código remoto.')
            href(name: 'githubRepo', title: loc('Project on GitHub','Projeto no GitHub'), url: 'https://github.com/MarcusVR/power-failure-lights-off', style: 'external', description: loc('Source code and documentation','Código-fonte e documentação'))
        }
    }
}
def installed() { initialize() }
def updated() { unsubscribe(); unschedule(); state.cycleActive = false; state.preEventSnapshot = [:]; state.indicatorSnapshot = [:]; initialize() }
def uninstalled() { unsubscribe(); unschedule() }
def initialize() {
    if (state.cycleActive == null) state.cycleActive = false
    if (state.indicatorSnapshot == null) state.indicatorSnapshot = [:]
    subscribe(location, 'powerRecovery', 'powerFailureHandler')
    if (indicatorDevices) subscribe(indicatorDevices, 'switch', 'indicatorEventHandler')
    runEvery5Minutes('snapshotIndicators')
    info(loc('Initialized; powerRecovery subscription requested','Inicializado; assinatura de powerRecovery solicitada'))
}
// Only powerRecovery initiates a cycle. Indicator events update history only.
def snapshotIndicators() {
    if (state.cycleActive) return
    Map snapshots = state.indicatorSnapshot ?: [:]
    indicatorDevices?.each { dev ->
        try {
            String id = dev.id.toString(); String s = normalized(dev.currentValue('switch'))
            if (s == 'off') snapshots[id] = [value:'off', time:now()]
            else if (s == 'on') snapshots.remove(id)
        } catch (Exception ex) { log.warn "[PFLO] Snapshot ${dev.displayName}: ${ex.message}" }
    }
    state.indicatorSnapshot = snapshots
}
def indicatorEventHandler(evt) {
    if (state.cycleActive || !evt.deviceId) return
    Map snapshots = state.indicatorSnapshot ?: [:]; String id = evt.deviceId.toString()
    if (evt.value == 'off') snapshots[id] = [value:'off', time:now()]
    else if (evt.value == 'on') snapshots.remove(id)
    state.indicatorSnapshot = snapshots
}
def powerFailureHandler(evt) {
    if (evt.name != 'powerRecovery') return
    if (state.cycleActive || now() < (state.blockedUntil ?: 0).toLong()) {
        info(loc('Duplicate/cooldown event ignored','Evento duplicado/em bloqueio ignorado')); return
    }
    state.cycleActive = true; state.retryCount = 0; state.eventTime = now()
    state.preEventSnapshot = new HashMap(state.indicatorSnapshot ?: [:])
    log.warn '[PFLO] ' + loc('powerRecovery received','powerRecovery recebido')
    runIn(initialDelay.toInteger(), 'prepareConfirmation', [overwrite:true])
}
boolean inWindow() {
    if (!windowStart || !windowEnd) return false
    long start = timeToday(windowStart).time, end = timeToday(windowEnd).time, current = now()
    if (start == end) return true
    return start < end ? (current >= start && current < end) : (current >= start || current < end)
}
def prepareConfirmation() {
    if (!state.cycleActive) return
    String mode = confirmationMode ?: 'disabled'
    if (mode in ['window','windowOnly'] && (!windowStart || !windowEnd)) {
        finishCycle(loc('Time window not configured','Período não configurado')); return
    }
    boolean inside = inWindow()
    if (mode == 'windowOnly' && !inside) { finishCycle(loc('Outside permitted window','Fora do período permitido')); return }
    boolean required = mode == 'always' || (mode in ['window','windowOnly'] && inside)
    if (!required) { executeShutdown(); return }
    if (!indicatorDevices || minimumOn.toInteger() > indicatorDevices.size()) {
        finishCycle(loc('Invalid indicator selection/count','Seleção/quantidade inválida de indicadores')); return
    }
    indicatorDevices.each { dev ->
        try { if (dev.hasCommand('refresh')) dev.refresh() }
        catch (Exception ex) { log.warn "[PFLO] Refresh ${dev.displayName}: ${ex.message}" }
    }
    runIn(indicatorSettle.toInteger(), 'evaluateIndicators', [overwrite:true])
}
def evaluateIndicators() {
    if (!state.cycleActive) return
    int qualifying = 0; long eventTime = (state.eventTime ?: 0).toLong()
    Map prior = state.preEventSnapshot ?: [:]
    indicatorDevices?.each { dev ->
        try {
            String value = normalized(dev.currentValue('switch'))
            if (value == 'on') {
                if (confirmationEvidence != 'transition') qualifying++
                else {
                    def baseline = prior[dev.id.toString()]
                    boolean wasOff = baseline?.value == 'off' && (baseline.time ?: 0).toLong() < eventTime
                    boolean newOn = wasOff && (dev.eventsSince(new Date(eventTime), [max:100])?.any { e -> e.name == 'switch' && e.value == 'on' && e.getUnixTime() >= eventTime } ?: false)
                    if (newOn) qualifying++
                }
            } else if (value == 'unknown') log.warn "[PFLO] UNKNOWN indicator: ${dev.displayName}"
        } catch (Exception ex) { log.warn "[PFLO] Indicator ${dev.displayName}: ${ex.message}" }
    }
    info(loc('Qualifying indicators','Indicadores válidos') + ": ${qualifying}/${minimumOn}")
    if (qualifying >= minimumOn.toInteger()) executeShutdown()
    else finishCycle(loc('Not corroborated; no OFF sent','Não corroborada; nenhum OFF enviado'))
}
def executeShutdown() {
    if (!state.cycleActive) return
    targetDevices?.each { dev -> sendOff(dev, loc('Initial','Inicial')) }
    scheduleVerification()
}
def sendOff(dev, String reason) {
    try {
        if (dryRun == true) { info("[DRY RUN] ${dev.displayName}: OFF (${reason})"); return }
        dev.off(); info("${dev.displayName}: OFF (${reason})")
    } catch (Exception ex) { log.error "[PFLO] OFF ${dev.displayName}: ${ex.message}" }
}
def scheduleVerification() {
    int delay = verifyDelay.toInteger() * (verifyUnit == 'minutes' ? 60 : 1)
    runIn(delay, 'verifyDevices', [overwrite:true])
}
def verifyDevices() {
    if (!state.cycleActive) return
    List stillOn = [], unknown = []; int offCount = 0
    targetDevices?.each { dev ->
        try {
            String value = normalized(dev.currentValue('switch'))
            if (value == 'on') stillOn << dev
            else if (value == 'off') offCount++
            else unknown << dev
        } catch (Exception ex) { unknown << dev }
    }
    info("OFF=${offCount}, ON=${stillOn.size()}, UNKNOWN=${unknown.size()}")
    if (unknown) log.warn '[PFLO] UNKNOWN: ' + unknown.collect { it.displayName }.join(', ')
    if (!stillOn && !unknown) { finishCycle(loc('All devices report OFF','Todos os dispositivos reportam OFF')); return }
    int count = (state.retryCount ?: 0).toInteger()
    if (count >= maxRetries.toInteger()) { finishCycle(loc('Retry limit reached with pending devices','Limite de reenvios com pendências')); return }
    state.retryCount = count + 1
    (stillOn + unknown).unique { it.id }.each { dev -> sendOff(dev, loc('Retry','Reenvio') + " ${state.retryCount}/${maxRetries}") }
    scheduleVerification()
}
String normalized(value) { String v = value?.toString()?.toLowerCase(); return v in ['on','off'] ? v : 'unknown' }
def finishCycle(String reason) {
    ['prepareConfirmation','evaluateIndicators','executeShutdown','verifyDevices'].each { unschedule(it) }
    state.blockedUntil = now() + cooldownSeconds.toLong() * 1000L
    state.cycleActive = false; state.retryCount = 0; state.preEventSnapshot = [:]; state.eventTime = null
    info(loc('Cycle finished: ','Ciclo concluído: ') + reason)
}
def info(String message) { if (enableLogging == true) log.info "[PFLO] ${message}" }
