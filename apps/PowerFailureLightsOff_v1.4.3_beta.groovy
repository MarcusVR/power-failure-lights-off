/*
 * Power Failure Lights OFF v1.4.3-beta
 * Copyright (c) 2026 Marcus Vinicius Rocha da Silva
 * MIT License - see LICENSE in the repository.
 * Hubitat C-8 Pro: experimental; validate powerRecovery delivery.
 */
definition(name: 'Power Failure Lights OFF', namespace: 'marcusvrocha', author: 'Marcus Vinícius Rocha da Silva', description: 'Power recovery lights OFF with optional confirmation', category: 'Convenience', menu: 'Apps', importUrl: 'https://raw.githubusercontent.com/MarcusVR/power-failure-lights-off/main/apps/PowerFailureLightsOff.groovy', documentationLink: 'https://github.com/MarcusVR/power-failure-lights-off/blob/main/README.md')

preferences { page(name: 'mainPage') }
def mainPage() {
    boolean pt = settings.appLanguage == 'pt-BR'
    dynamicPage(name: 'mainPage', title: 'Power Failure Lights OFF v1.4.3-beta', install: true, uninstall: true) {
        section(pt ? 'Idioma' : 'Language') {
            input name: 'appLanguage', type: 'enum', title: pt ? 'Idioma' : 'Language', options: ['en-US':'English (United States)', 'pt-BR':'Português (Brasil)'], defaultValue: 'en-US', required: true, submitOnChange: true
        }
        section(pt ? 'Dispositivos' : 'Devices') {
            input name: 'targetDevices', type: 'capability.switch', title: pt ? 'Dispositivos para desligar' : 'Devices to turn OFF', multiple: true, required: true
        }
        section(pt ? 'Temporização' : 'Timing') {
            input name: 'initialDelay', type: 'number', title: pt ? 'Atraso inicial (segundos)' : 'Initial delay (seconds)', defaultValue: 45, range: '1..3600', required: true
            input name: 'verifyDelay', type: 'number', title: pt ? 'Intervalo de verificação' : 'Verification interval', defaultValue: 30, range: '1..3600', required: true
            input name: 'verifyUnit', type: 'enum', title: pt ? 'Unidade' : 'Unit', options: ['seconds':pt ? 'Segundos' : 'Seconds', 'minutes':pt ? 'Minutos' : 'Minutes'], defaultValue: 'seconds', required: true
            input name: 'maxRetries', type: 'number', title: pt ? 'Reenvios máximos' : 'Maximum retries', defaultValue: 3, range: '0..10', required: true
        }
        section(pt ? 'Confirmação por indicadores' : 'Indicator confirmation') {
            input name: 'confirmationMode', type: 'enum', title: pt ? 'Política de confirmação' : 'Confirmation policy', options: ['disabled':pt ? 'Desabilitada' : 'Disabled', 'window':pt ? 'Exigir apenas no período' : 'Require during period', 'always':pt ? 'Exigir sempre' : 'Always require', 'windowOnly':pt ? 'Executar somente no período' : 'Run only during period'], defaultValue: 'disabled', required: true, submitOnChange: true
            input name: 'indicatorDevices', type: 'capability.switch', title: pt ? 'Indicadores' : 'Indicator lights', multiple: true, required: false
            input name: 'minimumOn', type: 'number', title: pt ? 'Mínimo de indicadores ON' : 'Minimum indicators ON', defaultValue: 1, range: '1..100', required: true
            input name: 'indicatorSettle', type: 'number', title: pt ? 'Espera após refresh (segundos)' : 'Wait after refresh (seconds)', defaultValue: 5, range: '1..120', required: true
            input name: 'confirmationEvidence', type: 'enum', title: pt ? 'Evidência' : 'Evidence', options: ['current':pt ? 'Atualmente ON' : 'Currently ON', 'transition':pt ? 'OFF antes / ON depois' : 'OFF before / ON after'], defaultValue: 'current', required: true
        }
        section(pt ? 'Período e modo do hub' : 'Period and hub mode') {
            input name: 'periodType', type: 'enum', title: pt ? 'Tipo de período' : 'Period type', options: ['fixed':pt ? 'Horário fixo' : 'Fixed time', 'solar':pt ? 'Nascer / pôr do sol' : 'Sunrise / sunset', 'mode':pt ? 'Modo do hub' : 'Hub mode'], defaultValue: 'fixed', required: true, submitOnChange: true
            if ((settings.periodType ?: 'fixed') == 'fixed') {
                input name: 'windowStart', type: 'time', title: pt ? 'Início' : 'Start', required: false
                input name: 'windowEnd', type: 'time', title: pt ? 'Fim' : 'End', required: false
            } else if (settings.periodType == 'solar') {
                input name: 'solarStart', type: 'enum', title: pt ? 'Início solar' : 'Solar start', options: ['sunrise':'Sunrise', 'sunset':'Sunset'], defaultValue: 'sunset', required: true
                input name: 'solarEnd', type: 'enum', title: pt ? 'Fim solar' : 'Solar end', options: ['sunrise':'Sunrise', 'sunset':'Sunset'], defaultValue: 'sunrise', required: true
                input name: 'startOffset', type: 'number', title: pt ? 'Deslocamento início (minutos)' : 'Start offset (minutes)', defaultValue: 0, range: '-180..180', required: true
                input name: 'endOffset', type: 'number', title: pt ? 'Deslocamento fim (minutos)' : 'End offset (minutes)', defaultValue: 0, range: '-180..180', required: true
            } else {
                input name: 'allowedModes', type: 'mode', title: pt ? 'Modos permitidos' : 'Allowed hub modes', multiple: true, required: false
            }
            paragraph(pt ? 'O período controla a política de confirmação; não cria um novo gatilho. No modo solar, os extremos são recalculados no momento do evento.' : 'The period controls the confirmation policy; it does not create a new trigger. Solar boundaries are recalculated when the event is handled.')
        }
        section(pt ? 'Segurança e diagnóstico' : 'Safety and diagnostics') {
            input name: 'cooldownSeconds', type: 'number', title: pt ? 'Bloqueio após ciclo (segundos)' : 'Cooldown after cycle (seconds)', defaultValue: 300, range: '0..86400', required: true
            input name: 'dryRun', type: 'bool', title: pt ? 'Modo de teste (não enviar OFF)' : 'Test mode (do not send OFF)', defaultValue: true
            input name: 'enableLogging', type: 'bool', title: pt ? 'Logs detalhados' : 'Detailed logging', defaultValue: true
        }
    }
}

def installed() { initialize() }
def updated() { unsubscribe(); unschedule(); state.clear(); initialize() }
def initialize() {
    state.cycleActive = false
    state.indicatorSnapshot = [:]
    subscribe(location, 'powerRecovery', 'powerFailureHandler')
    if (indicatorDevices) subscribe(indicatorDevices, 'switch', 'indicatorEventHandler')
    runEvery5Minutes('snapshotIndicators')
    info('Initialized / Inicializado')
}
def info(String s) { if (settings.enableLogging != false) log.info "[PFLO] ${s}" }
String sw(v) { String x = v?.toString()?.toLowerCase(); x in ['on','off'] ? x : 'unknown' }
def snapshotIndicators() {
    if (state.cycleActive) return
    Map snap = state.indicatorSnapshot ?: [:]
    indicatorDevices?.each { d ->
        try { String id = d.id.toString(); if (sw(d.currentValue('switch')) == 'off') snap[id] = [value:'off',time:now()]; else snap.remove(id) }
        catch (Exception e) { log.warn "[PFLO] Indicator snapshot: ${e.message}" }
    }
    state.indicatorSnapshot = snap
}
def indicatorEventHandler(evt) {
    if (state.cycleActive) return
    Map snap = state.indicatorSnapshot ?: [:]
    String id = evt.deviceId?.toString()
    if (!id) return
    if (sw(evt.value) == 'off') snap[id] = [value:'off',time:now()]
    else snap.remove(id)
    state.indicatorSnapshot = snap
}
def powerFailureHandler(evt) {
    if (evt.name != 'powerRecovery') return
    Long t = now()
    if (state.cycleActive || t < ((state.blockedUntil ?: 0) as Long)) { info('Duplicate/cooldown / Duplicado/bloqueio'); return }
    state.cycleActive = true
    state.eventTime = t
    state.retryCount = 0
    state.preEventSnapshot = new HashMap(state.indicatorSnapshot ?: [:])
    log.warn '[PFLO] powerRecovery received / recebido'
    runIn((settings.initialDelay ?: 45) as Integer, 'prepareConfirmation', [overwrite:true])
}
Boolean insidePeriod() {
    String type = settings.periodType ?: 'fixed'
    if (type == 'mode') {
        def selected = settings.allowedModes
        List names = selected instanceof Collection ? selected.collect { it.toString() } : (selected ? [selected.toString()] : [])
        return names && names.contains(location.getMode()?.toString())
    }
    Long t = now(); Long a; Long b
    if (type == 'solar') {
        Map solar = getSunriseAndSunset()
        if (!solar?.sunrise || !solar?.sunset) { log.warn '[PFLO] Solar times unavailable'; return false }
        a = (solar[settings.solarStart ?: 'sunset'] as Date).time + (((settings.startOffset ?: 0) as Long) * 60000L)
        b = (solar[settings.solarEnd ?: 'sunrise'] as Date).time + (((settings.endOffset ?: 0) as Long) * 60000L)
    } else {
        if (!settings.windowStart || !settings.windowEnd) { log.warn '[PFLO] Fixed time not configured'; return false }
        a = timeToday(settings.windowStart).time
        b = timeToday(settings.windowEnd).time
    }
    if (a == b) return true
    if (a < b) return t >= a && t < b
    // Crossing midnight: e.g. sunset -> sunrise, including solar offsets.
    return t >= a || t < b
}
def prepareConfirmation() {
    if (!state.cycleActive) return
    String policy = settings.confirmationMode ?: 'disabled'
    boolean inPeriod = false
    if (policy in ['window','windowOnly']) {
        try { inPeriod = insidePeriod() } catch (Exception e) { log.error "[PFLO] Period error: ${e.message}"; finishCycle('Period evaluation failed'); return }
    }
    if (policy == 'windowOnly' && !inPeriod) { finishCycle('Outside allowed period'); return }
    boolean required = policy == 'always' || ((policy in ['window','windowOnly']) && inPeriod)
    if (!required) { executeShutdown(); return }
    if (!indicatorDevices || (settings.minimumOn as Integer) > indicatorDevices.size()) { finishCycle('Invalid indicators'); return }
    indicatorDevices.each { d -> try { if (d.hasCommand('refresh')) d.refresh() } catch (Exception e) { log.warn "[PFLO] Refresh ${d.displayName}: ${e.message}" } }
    runIn((settings.indicatorSettle ?: 5) as Integer, 'evaluateIndicators', [overwrite:true])
}
def evaluateIndicators() {
    if (!state.cycleActive) return
    int confirmed = 0
    Map baseline = state.preEventSnapshot ?: [:]
    Long eventTime = (state.eventTime ?: 0) as Long
    indicatorDevices?.each { d ->
        try {
            if (sw(d.currentValue('switch')) != 'on') return
            if (settings.confirmationEvidence != 'transition') { confirmed++; return }
            def old = baseline[d.id.toString()]
            if (old?.value != 'off' || ((old.time ?: 0) as Long) >= eventTime) return
            def events = d.eventsSince(new Date(eventTime), [max:100])
            if (events?.any { e -> e.name == 'switch' && e.value == 'on' && e.getUnixTime() >= eventTime }) confirmed++
        } catch (Exception e) { log.warn "[PFLO] Indicator ${d.displayName}: ${e.message}" }
    }
    info("Confirmed indicators / Indicadores confirmados: ${confirmed}")
    if (confirmed >= ((settings.minimumOn ?: 1) as Integer)) executeShutdown()
    else finishCycle('Confirmation failed / Confirmação falhou')
}
def executeShutdown() {
    if (!state.cycleActive) return
    targetDevices?.each { d -> sendOff(d, 'Initial') }
    scheduleVerification()
}
def sendOff(d, String reason) {
    try {
        if (settings.dryRun != false) { log.warn "[PFLO] DRY RUN: ${d.displayName} (${reason})"; return }
        d.off(); info("OFF: ${d.displayName} (${reason})")
    } catch (Exception e) { log.error "[PFLO] OFF ${d.displayName}: ${e.message}" }
}
def scheduleVerification() {
    int seconds = ((settings.verifyDelay ?: 30) as Integer) * (settings.verifyUnit == 'minutes' ? 60 : 1)
    runIn(seconds, 'verifyDevices', [overwrite:true])
}
def verifyDevices() {
    if (!state.cycleActive) return
    def pending = []
    targetDevices?.each { d ->
        try { if (sw(d.currentValue('switch')) != 'off') pending << d }
        catch (Exception e) { pending << d }
    }
    if (!pending) { finishCycle('All devices OFF'); return }
    int n = (state.retryCount ?: 0) as Integer
    if (n >= ((settings.maxRetries ?: 0) as Integer)) { finishCycle('Retry limit reached / Limite de reenvios'); return }
    state.retryCount = n + 1
    pending.unique { it.id }.each { d -> sendOff(d, "Retry ${state.retryCount}") }
    scheduleVerification()
}
def finishCycle(String reason) {
    ['prepareConfirmation','evaluateIndicators','verifyDevices'].each { unschedule(it) }
    state.blockedUntil = now() + (((settings.cooldownSeconds ?: 0) as Long) * 1000L)
    state.cycleActive = false
    state.preEventSnapshot = [:]
    info("Cycle finished / Ciclo encerrado: ${reason}")
}
