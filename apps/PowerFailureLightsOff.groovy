/*
 * Power Failure Lights OFF - v1.4.4-beta
 * Copyright (c) 2026 Marcus Vinícius Rocha da Silva
 * MIT License; see LICENSE in the project repository.
 * Experimental: validate powerRecovery delivery on target Hubitat firmware.
 */
definition(name: 'Power Failure Lights OFF', namespace: 'marcusvrocha', author: 'Marcus Vinícius Rocha da Silva', description: 'Power recovery OFF with optional indicators and read-only power diagnostics', category: 'Convenience', menu: 'Apps', importUrl: 'https://raw.githubusercontent.com/MarcusVR/power-failure-lights-off/main/apps/PowerFailureLightsOff.groovy', documentationLink: 'https://github.com/MarcusVR/power-failure-lights-off/blob/main/README.md')
preferences { page(name: 'mainPage') }
def mainPage() {
    boolean pt = settings.appLanguage == 'pt-BR'
    dynamicPage(name:'mainPage', title:'Power Failure Lights OFF v1.4.4-beta', install:true, uninstall:true) {
        section(pt ? 'Idioma' : 'Language') {
            input name:'appLanguage', type:'enum', title:pt ? 'Idioma' : 'Language', options:['en-US':'English (United States)','pt-BR':'Português (Brasil)'], defaultValue:'en-US', required:true, submitOnChange:true
        }
        section(pt ? 'Dispositivos a desligar' : 'Devices to turn OFF') {
            input name:'targetDevices', type:'capability.switch', title:pt ? 'Lâmpadas e interruptores' : 'Bulbs and switches', multiple:true, required:true
        }
        section(pt ? 'Temporização' : 'Timing') {
            input name:'initialDelay', type:'number', title:pt ? 'Atraso inicial (segundos)' : 'Initial delay (seconds)', defaultValue:45, range:'1..3600', required:true
            input name:'verifyDelay', type:'number', title:pt ? 'Intervalo de verificação' : 'Verification interval', defaultValue:30, range:'1..3600', required:true
            input name:'verifyUnit', type:'enum', title:pt ? 'Unidade' : 'Unit', options:['seconds':pt ? 'Segundos' : 'Seconds','minutes':pt ? 'Minutos' : 'Minutes'], defaultValue:'seconds', required:true
            input name:'maxRetries', type:'number', title:pt ? 'Reenvios máximos' : 'Maximum retries', defaultValue:3, range:'0..10', required:true
        }
        section(pt ? 'Confirmação por luzes' : 'Indicator confirmation') {
            input name:'confirmationMode', type:'enum', title:pt ? 'Política' : 'Policy', options:['disabled':pt ? 'Desabilitada' : 'Disabled','window':pt ? 'Exigir no período' : 'Require during period','always':pt ? 'Exigir sempre' : 'Always require','windowOnly':pt ? 'Executar apenas no período' : 'Run only during period'], defaultValue:'disabled', required:true
            input name:'indicatorDevices', type:'capability.switch', title:pt ? 'Indicadores' : 'Indicator lights', multiple:true, required:false
            input name:'minimumOn', type:'number', title:pt ? 'Mínimo de indicadores ON' : 'Minimum indicators ON', defaultValue:1, range:'1..100', required:true
            input name:'indicatorSettle', type:'number', title:pt ? 'Espera após refresh (segundos)' : 'Wait after refresh (seconds)', defaultValue:5, range:'1..120', required:true
            input name:'confirmationEvidence', type:'enum', title:pt ? 'Critério' : 'Evidence', options:['current':pt ? 'Atualmente ON' : 'Currently ON','transition':pt ? 'OFF antes / ON depois' : 'OFF before / ON after'], defaultValue:'current', required:true
        }
        section(pt ? 'Período do hub' : 'Hub period') {
            input name:'periodType', type:'enum', title:pt ? 'Tipo de período' : 'Period type', options:['fixed':pt ? 'Horário fixo' : 'Fixed time','solar':pt ? 'Nascer / pôr do sol' : 'Sunrise / sunset','mode':pt ? 'Modo do hub' : 'Hub mode'], defaultValue:'fixed', required:true, submitOnChange:true
            if ((settings.periodType ?: 'fixed') == 'fixed') {
                input name:'windowStart', type:'time', title:pt ? 'Início' : 'Start', required:false
                input name:'windowEnd', type:'time', title:pt ? 'Fim' : 'End', required:false
            } else if (settings.periodType == 'solar') {
                input name:'solarStart', type:'enum', title:pt ? 'Início solar' : 'Solar start', options:['sunrise':'Sunrise','sunset':'Sunset'], defaultValue:'sunset', required:true
                input name:'solarEnd', type:'enum', title:pt ? 'Fim solar' : 'Solar end', options:['sunrise':'Sunrise','sunset':'Sunset'], defaultValue:'sunrise', required:true
                input name:'startOffset', type:'number', title:pt ? 'Deslocamento início (minutos)' : 'Start offset (minutes)', defaultValue:0, range:'-180..180', required:true
                input name:'endOffset', type:'number', title:pt ? 'Deslocamento fim (minutos)' : 'End offset (minutes)', defaultValue:0, range:'-180..180', required:true
            } else {
                input name:'allowedModes', type:'mode', title:pt ? 'Modos permitidos' : 'Allowed hub modes', multiple:true, required:false
            }
        }
        section(pt ? 'Monitoramento elétrico (somente leitura)' : 'Power monitoring (read-only)') {
            input name:'powerMonitoringEnabled', type:'bool', title:pt ? 'Ativar diagnóstico de potência' : 'Enable power diagnostics', defaultValue:false, submitOnChange:true
            if (settings.powerMonitoringEnabled == true) {
                paragraph(pt ? 'Selecione medidores Shelly, Tuya ou outros que exponham PowerMeter. Os grupos são rótulos lógicos; não comprovam o circuito elétrico. Nenhum comando ON/OFF será enviado a esses medidores.' : 'Select Shelly, Tuya, or other PowerMeter devices. Groups are logical labels, not proof of electrical circuit membership. No ON/OFF commands are sent to these meters.')
                input name:'powerGroupAName', type:'text', title:pt ? 'Nome do grupo A' : 'Group A name', defaultValue:'Laundry', required:false
                input name:'powerGroupA', type:'capability.powerMeter', title:pt ? 'Medidores do grupo A' : 'Group A meters', multiple:true, required:false
                input name:'powerGroupBName', type:'text', title:pt ? 'Nome do grupo B' : 'Group B name', defaultValue:'Lighting', required:false
                input name:'powerGroupB', type:'capability.powerMeter', title:pt ? 'Medidores do grupo B' : 'Group B meters', multiple:true, required:false
                input name:'powerMonitorDelay', type:'number', title:pt ? 'Atraso da leitura (segundos)' : 'Reading delay (seconds)', defaultValue:15, range:'1..300', required:true
                input name:'maxPowerAge', type:'number', title:pt ? 'Idade máxima da leitura (minutos)' : 'Maximum reading age (minutes)', defaultValue:10, range:'1..1440', required:true
                input name:'powerDetailedLogging', type:'bool', title:pt ? 'Logs por medidor' : 'Per-meter logs', defaultValue:true
                paragraph(pt ? 'O diagnóstico não impede nem autoriza o desligamento. Uma leitura 0 W não comprova ausência de energia.' : 'Diagnostics neither authorize nor block shutdown. A 0 W reading does not prove an outage.')
            }
        }
        section(pt ? 'Segurança' : 'Safety') {
            input name:'cooldownSeconds', type:'number', title:pt ? 'Bloqueio entre ciclos (segundos)' : 'Cycle cooldown (seconds)', defaultValue:300, range:'0..86400', required:true
            input name:'dryRun', type:'bool', title:pt ? 'Modo de teste (não enviar OFF)' : 'Test mode (do not send OFF)', defaultValue:true
            input name:'enableLogging', type:'bool', title:pt ? 'Logs detalhados' : 'Detailed logs', defaultValue:true
        }
    }
}

def installed() { initialize() }
def updated() { unsubscribe(); unschedule(); state.cycleActive = false; initialize() }
def initialize() {
    if (state.cycleActive == null) state.cycleActive = false
    if (state.indicatorSnapshot == null) state.indicatorSnapshot = [:]
    subscribe(location, 'powerRecovery', 'powerFailureHandler')
    if (indicatorDevices) subscribe(indicatorDevices, 'switch', 'indicatorEventHandler')
    runEvery5Minutes('snapshotIndicators')
    info('Initialized / Inicializado v1.4.4-beta')
}
def info(String s) { if (settings.enableLogging != false) log.info "[PFLO] ${s}" }
String sw(v) { String x = v?.toString()?.toLowerCase(); return x in ['on','off'] ? x : 'unknown' }
def snapshotIndicators() {
    if (state.cycleActive) return
    Map snap = state.indicatorSnapshot ?: [:]
    indicatorDevices?.each { d ->
        try { String id = d.id.toString(); if (sw(d.currentValue('switch')) == 'off') snap[id] = [value:'off',time:now()]; else snap.remove(id) }
        catch (Exception e) { log.warn "[PFLO] Indicator snapshot ${d.displayName}: ${e.message}" }
    }
    state.indicatorSnapshot = snap
}
def indicatorEventHandler(evt) {
    if (state.cycleActive) return
    String id = evt.deviceId?.toString(); if (!id) return
    Map snap = state.indicatorSnapshot ?: [:]
    if (sw(evt.value) == 'off') snap[id] = [value:'off',time:now()]; else snap.remove(id)
    state.indicatorSnapshot = snap
}
def powerFailureHandler(evt) {
    if (evt.name != 'powerRecovery') return
    Long t = now()
    if (state.cycleActive || t < ((state.blockedUntil ?: 0) as Long)) { info('Duplicate/cooldown / Duplicado/bloqueio'); return }
    state.cycleActive = true; state.eventTime = t; state.retryCount = 0
    state.preEventSnapshot = new HashMap(state.indicatorSnapshot ?: [:])
    log.warn '[PFLO] powerRecovery received / recebido'
    if (settings.powerMonitoringEnabled == true) runIn((settings.powerMonitorDelay ?: 15) as Integer, 'monitorPower', [overwrite:true])
    runIn((settings.initialDelay ?: 45) as Integer, 'prepareConfirmation', [overwrite:true])
}
// Time-of-day comparisons use local hub timezone. Solar boundaries are evaluated
// for yesterday, today and tomorrow to handle sunset-to-next-sunrise windows.
Boolean insidePeriod() {
    String type = settings.periodType ?: 'fixed'
    if (type == 'mode') {
        def sel = settings.allowedModes
        List names = sel instanceof Collection ? sel.collect { it.toString() } : (sel ? [sel.toString()] : [])
        return names.contains(location.getMode()?.toString())
    }
    Long t = now()
    if (type == 'fixed') {
        if (!settings.windowStart || !settings.windowEnd) throw new IllegalStateException('Fixed period missing start/end')
        Long a = timeToday(settings.windowStart).time; Long b = timeToday(settings.windowEnd).time
        if (a == b) return true
        return a < b ? (t >= a && t < b) : (t >= a || t < b)
    }
    String startKey = settings.solarStart ?: 'sunset'; String endKey = settings.solarEnd ?: 'sunrise'
    if (startKey == endKey && ((settings.startOffset ?: 0) as Integer) == ((settings.endOffset ?: 0) as Integer)) throw new IllegalStateException('Solar start/end are identical')
    TimeZone tz = location.timeZone
    Calendar cal = Calendar.getInstance(tz)
    cal.setTimeInMillis(t)
    List dates = []
    [-1,0,1].each { offset -> Calendar c = (Calendar) cal.clone(); c.add(Calendar.DATE, offset); dates << c.time }
    for (Date day : dates) {
        Map solar = getSunriseAndSunset(date:day)
        if (!solar?.sunrise || !solar?.sunset) throw new IllegalStateException('Solar times unavailable')
        Long a = (solar[startKey] as Date).time + (((settings.startOffset ?: 0) as Long) * 60000L)
        Long b = (solar[endKey] as Date).time + (((settings.endOffset ?: 0) as Long) * 60000L)
        if (b <= a) {
            Calendar next = Calendar.getInstance(tz); next.setTime(day); next.add(Calendar.DATE, 1)
            Map tomorrow = getSunriseAndSunset(date:next.time)
            if (!tomorrow?.get(endKey)) throw new IllegalStateException('Next solar boundary unavailable')
            b = (tomorrow[endKey] as Date).time + (((settings.endOffset ?: 0) as Long) * 60000L)
        }
        if (t >= a && t < b) return true
    }
    return false
}
def prepareConfirmation() {
    if (!state.cycleActive) return
    String policy = settings.confirmationMode ?: 'disabled'; boolean inPeriod = false
    if (policy in ['window','windowOnly']) {
        try { inPeriod = insidePeriod() } catch (Exception e) { log.error "[PFLO] Period: ${e.message}"; finishCycle('Period error'); return }
    }
    if (policy == 'windowOnly' && !inPeriod) { finishCycle('Outside allowed period'); return }
    boolean required = policy == 'always' || (policy in ['window','windowOnly'] && inPeriod)
    if (!required) { executeShutdown(); return }
    if (!indicatorDevices || (settings.minimumOn as Integer) > indicatorDevices.size()) { finishCycle('Invalid indicator selection'); return }
    indicatorDevices.each { d -> try { if (d.hasCommand('refresh')) d.refresh() } catch (Exception e) { log.warn "[PFLO] Refresh ${d.displayName}: ${e.message}" } }
    runIn((settings.indicatorSettle ?: 5) as Integer, 'evaluateIndicators', [overwrite:true])
}
def evaluateIndicators() {
    if (!state.cycleActive) return
    int confirmed = 0; Map baseline = state.preEventSnapshot ?: [:]; Long eventTime = (state.eventTime ?: 0) as Long
    indicatorDevices?.each { d ->
        try {
            if (sw(d.currentValue('switch')) == 'on') {
                if (settings.confirmationEvidence != 'transition') confirmed++
                else {
                    def old = baseline[d.id.toString()]
                    if (old?.value == 'off' && ((old.time ?: 0) as Long) < eventTime) {
                        def events = d.eventsSince(new Date(eventTime), [max:100])
                        if (events?.any { e -> e.name == 'switch' && e.value == 'on' && e.getUnixTime() >= eventTime }) confirmed++
                    }
                }
            }
        } catch (Exception e) { log.warn "[PFLO] Indicator ${d.displayName}: ${e.message}" }
    }
    info("Confirmed indicators: ${confirmed}")
    if (confirmed >= ((settings.minimumOn ?: 1) as Integer)) executeShutdown(); else finishCycle('Confirmation failed')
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
    targetDevices?.each { d -> try { if (sw(d.currentValue('switch')) != 'off') pending << d } catch (Exception e) { pending << d } }
    if (!pending) { finishCycle('All devices OFF'); return }
    int n = (state.retryCount ?: 0) as Integer
    if (n >= ((settings.maxRetries ?: 0) as Integer)) { finishCycle('Retry limit reached'); return }
    state.retryCount = n + 1
    pending.unique { it.id }.each { d -> sendOff(d, "Retry ${state.retryCount}") }
    scheduleVerification()
}
// Diagnostics only. This function NEVER issues device commands or affects shutdown.
def monitorPower() {
    if (settings.powerMonitoringEnabled != true) return
    Map groups = [(settings.powerGroupAName ?: 'Group A'):(settings.powerGroupA ?: []), (settings.powerGroupBName ?: 'Group B'):(settings.powerGroupB ?: [])]
    Long cutoff = now() - (((settings.maxPowerAge ?: 10) as Long) * 60000L)
    Set visited = [] as Set
    groups.each { groupName, devices ->
        List list = devices instanceof Collection ? devices : (devices ? [devices] : [])
        int fresh = 0; int unknown = 0; BigDecimal total = 0G
        list.each { d ->
            try {
                if (!visited.add(d.id.toString())) { info("Power meter repeated in another group: ${d.displayName}"); return }
                def raw = d.currentValue('power')
                BigDecimal watts = raw == null ? null : new BigDecimal(raw.toString())
                // Verify freshness from the most recent power event, not the age of app execution.
                def recent = d.eventsSince(new Date(cutoff), [max:100])
                boolean hasRecentPower = recent?.any { e -> e.name == 'power' && e.getUnixTime() >= cutoff } ?: false
                if (watts == null || watts < 0G || !hasRecentPower) {
                    unknown++
                    if (settings.powerDetailedLogging != false) log.warn "[PFLO] POWER UNKNOWN/STALE group=${groupName} device=${d.displayName} value=${raw}"
                } else {
                    fresh++; total += watts
                    if (settings.powerDetailedLogging != false) info("POWER group=${groupName} device=${d.displayName} watts=${watts}")
                }
            } catch (Exception e) { unknown++; log.warn "[PFLO] POWER UNKNOWN group=${groupName} device=${d.displayName}: ${e.message}" }
        }
        info("POWER SUMMARY group=${groupName} fresh=${fresh} unknown=${unknown} observedWatts=${total} (selected loads only)")
    }
}
def finishCycle(String reason) {
    ['prepareConfirmation','evaluateIndicators','verifyDevices'].each { unschedule(it) }
    state.blockedUntil = now() + (((settings.cooldownSeconds ?: 0) as Long) * 1000L)
    state.cycleActive = false; state.preEventSnapshot = [:]
    info("Cycle finished: ${reason}")
}
